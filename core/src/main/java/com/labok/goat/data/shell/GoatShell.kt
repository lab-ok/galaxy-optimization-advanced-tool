package com.labok.goat.data.shell

import android.os.IBinder
import android.os.Parcel
import android.os.ParcelFileDescriptor
import java.io.FileDescriptor
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * GOAT 셸 도우미(셸 권한 app_process, 서버 쪽은 appsize 모듈의 DensityServer)와 이야기하는 앱 쪽 통로.
 * Shizuku 없이 셸 권한 일을 하려고 Shizuku가 주던 두 가지를 같은 모양으로 준다.
 * - [newProcess]: 셸 권한으로 명령을 띄우고 입출력을 파이프로 받는다(Shizuku.newProcess 대신).
 * - [wrap]: 시스템 서비스 바인더 호출을 도우미가 대신 보내 셸 권한으로 처리되게 한다(ShizukuBinderWrapper 대신).
 * 도우미는 GOAT uid가 아닌 호출을 모두 거절한다. 도우미를 띄우는 길은 PC adb([DensityServer.startCommand])와 폰 안 무선 디버깅(다음 단계)이다.
 */
object GoatShell {
    const val DESCRIPTOR = "com.labok.goat.IDensityShell"
    /** 도우미 판 번호. 2부터 [EXEC]·[TRANSACT]를 안다. */
    const val VERSION = 2
    const val PING = IBinder.FIRST_CALL_TRANSACTION
    // GET(+1)·SET(+2)·EXIT(+3)은 앱별 배율용(DensityServer)
    const val EXEC = PING + 4
    const val TRANSACT = PING + 5

    /** 띄운 명령 하나를 다루는 바인더의 코드. */
    const val PROC_DESCRIPTOR = "com.labok.goat.IGoatProcess"
    const val PROC_WAIT = IBinder.FIRST_CALL_TRANSACTION
    const val PROC_EXIT_VALUE = PROC_WAIT + 1
    const val PROC_DESTROY = PROC_WAIT + 2
    const val PROC_ALIVE = PROC_WAIT + 3

    private val binder = MutableStateFlow<IBinder?>(null)
    private val version = MutableStateFlow(0)

    /** 연결된 도우미(없으면 null). */
    val connected: StateFlow<IBinder?> = binder.asStateFlow()

    /** 도우미가 명령 실행·호출 대행까지 할 수 있는지(판 2 이상). */
    fun ready(): Boolean = binder.value?.isBinderAlive == true && version.value >= VERSION

    private val listeners = java.util.concurrent.CopyOnWriteArrayList<() -> Unit>()

    /** 도우미가 붙거나 떨어질 때 부른다(ShizukuAccess가 상태를 다시 읽는다). */
    fun addListener(l: () -> Unit) {
        listeners += l
    }

    fun attach(b: IBinder) {
        runCatching { b.linkToDeath({ if (binder.compareAndSet(b, null)) { version.value = 0; listeners.forEach { it() } } }, 0) }.onFailure { return }
        binder.value = b
        version.value = runCatching { ping(b) }.getOrDefault(0)
        listeners.forEach { it() }
    }

    fun detach() {
        binder.value = null
        version.value = 0
        listeners.forEach { it() }
    }

    private fun ping(b: IBinder): Int {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            data.writeInterfaceToken(DESCRIPTOR)
            b.transact(PING, data, reply, 0)
            reply.readException()
            reply.readInt()
        } finally {
            data.recycle()
            reply.recycle()
        }
    }

    /** 셸 권한으로 `sh -c [command]`를 띄운다. 도우미가 없으면 IllegalStateException. */
    fun newProcess(command: String): Process {
        val b = binder.value ?: throw IllegalStateException("GOAT shell helper not connected")
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeInterfaceToken(DESCRIPTOR)
            data.writeString(command)
            b.transact(EXEC, data, reply, 0)
            reply.readException()
            val handle = reply.readStrongBinder()
            val stdin = ParcelFileDescriptor.CREATOR.createFromParcel(reply)
            val stdout = ParcelFileDescriptor.CREATOR.createFromParcel(reply)
            val stderr = ParcelFileDescriptor.CREATOR.createFromParcel(reply)
            return RemoteProcess(handle, stdin, stdout, stderr)
        } finally {
            data.recycle()
            reply.recycle()
        }
    }

    /** [original](앱에서 얻은 시스템 서비스 바인더)에 보내는 호출을 도우미가 셸 권한으로 대신 보내게 감싼다. */
    fun wrap(original: IBinder): IBinder = Wrapper(original)

    /** 도우미에서 도는 명령. 입출력은 파이프, 기다리기·끝내기는 도우미 쪽 바인더로. */
    private class RemoteProcess(
        private val handle: IBinder,
        stdin: ParcelFileDescriptor,
        stdout: ParcelFileDescriptor,
        stderr: ParcelFileDescriptor
    ) : Process() {
        private val input = ParcelFileDescriptor.AutoCloseOutputStream(stdin)
        private val output = ParcelFileDescriptor.AutoCloseInputStream(stdout)
        private val error = ParcelFileDescriptor.AutoCloseInputStream(stderr)

        override fun getOutputStream(): OutputStream = input
        override fun getInputStream(): InputStream = output
        override fun getErrorStream(): InputStream = error
        override fun waitFor(): Int = call(PROC_WAIT)
        override fun exitValue(): Int = call(PROC_EXIT_VALUE).also { if (it == Int.MIN_VALUE) throw IllegalThreadStateException("process hasn't exited") }
        override fun destroy() {
            runCatching { call(PROC_DESTROY) }
        }

        private fun call(code: Int): Int {
            val data = Parcel.obtain()
            val reply = Parcel.obtain()
            return try {
                data.writeInterfaceToken(PROC_DESCRIPTOR)
                handle.transact(code, data, reply, 0)
                reply.readException()
                reply.readInt()
            } finally {
                data.recycle()
                reply.recycle()
            }
        }
    }

    /** ShizukuBinderWrapper와 같은 방식: transact만 도우미를 거치고 나머지는 원래 바인더에 맡긴다. */
    private class Wrapper(private val original: IBinder) : IBinder {
        override fun transact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            val b = binder.value ?: throw IllegalStateException("GOAT shell helper not connected")
            val forward = Parcel.obtain()
            try {
                forward.writeInterfaceToken(DESCRIPTOR)
                forward.writeStrongBinder(original)
                forward.writeInt(code)
                forward.writeInt(flags)
                forward.appendFrom(data, 0, data.dataSize())
                // 받는 쪽이 한 방향 호출이어도 도우미까지는 기다려서 오류를 받는다(Shizuku와 같다)
                return b.transact(TRANSACT, forward, reply, 0)
            } finally {
                forward.recycle()
            }
        }

        override fun getInterfaceDescriptor(): String? = original.interfaceDescriptor
        override fun pingBinder(): Boolean = original.pingBinder()
        override fun isBinderAlive(): Boolean = original.isBinderAlive
        override fun queryLocalInterface(descriptor: String): android.os.IInterface? = null
        override fun dump(fd: FileDescriptor, args: Array<out String>?) = original.dump(fd, args)
        override fun dumpAsync(fd: FileDescriptor, args: Array<out String>?) = original.dumpAsync(fd, args)
        override fun linkToDeath(recipient: IBinder.DeathRecipient, flags: Int) = original.linkToDeath(recipient, flags)
        override fun unlinkToDeath(recipient: IBinder.DeathRecipient, flags: Int) = original.unlinkToDeath(recipient, flags)
    }
}

package com.labok.goat.data.appsize

import com.labok.goat.AppBuild
import android.content.AttributionSource
import android.os.Binder
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.os.Parcelable
import com.labok.goat.data.shell.GoatShell
import android.os.Handler
import android.os.IBinder
import android.os.IInterface
import android.os.Looper
import android.os.Parcel
import android.os.Process
import com.labok.goat.data.HiddenApi
import com.labok.goat.domain.AppDensityPolicy
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import kotlin.system.exitProcess

/**
 * GOAT 셸 도우미(Shizuku가 없을 때의 예비 경로). PC에서 adb 셸로 한 번 띄우면 셸 권한(uid 2000)으로 돌면서
 * GOAT에 바인더 하나를 건네고, 앱별 화면 크기 '읽기·바꾸기' 두 가지만 대신 해 준다.
 * 삼성 함수(IActivityTaskManager.getCustomDensity/setUserCustomDensity)가 앱에는 줄 수 없는
 * MANAGE_ACTIVITY_TASKS 권한을 요구하기 때문이다(adb 셸은 이 권한을 가지고 있다).
 *
 * 안전 장치
 * - 호출자 확인: GOAT uid가 아닌 요청은 모두 거절한다.
 * - 기능: 판 2부터 Shizuku 대신 셸 명령 실행·시스템 서비스 호출 대행([GoatShell])도 한다. 앱별 배율 값은 삼성이 허용하는 단계와 0(기본)만 받는다([AppDensityPolicy]).
 * - 수명: 폰을 다시 켜기 전까지 남는다. GOAT 프로세스가 정리되면 다시 뜰 때 바인더를 다시 건넨다(판 2, Shizuku 대신 쓰기).
 *
 * 띄우는 명령은 [startCommand]가 만든다. 앱 쪽 연결은 [ShellBridgeProvider]·[DensityShell].
 */
object DensityServer {
    const val PKG = AppBuild.APPLICATION_ID
    const val AUTHORITY = "$PKG.shell"
    const val DESCRIPTOR = "com.labok.goat.IDensityShell"
    /** 2부터 명령 실행([GoatShell.EXEC])·호출 대행([GoatShell.TRANSACT])도 한다(Shizuku 없이 쓰기, 261211). */
    const val VERSION = GoatShell.VERSION
    const val PING = IBinder.FIRST_CALL_TRANSACTION
    const val GET = PING + 1
    const val SET = PING + 2
    const val EXIT = PING + 3

    /** GOAT가 정리된 뒤 다시 건네기까지 기다리는 시간. 시스템이 GOAT를 띄워 주므로 짧게 둔다. */
    private const val REBIND_MS = 5_000L

    /** PC PowerShell(platform-tools 폴더)에서 실행할 명령. 작은따옴표 안이라 $( )를 PowerShell이 건드리지 않는다. */
    fun startCommand(): String = ".\\adb shell 'CLASSPATH=\$(pm path $PKG | cut -d: -f2) setsid app_process /system/bin --nice-name=goat_shell " +
        "${DensityServer::class.java.name} > /data/local/tmp/goat-shell.log 2>&1 &'"

    @JvmStatic
    fun main(args: Array<String>) {
        log("시작 uid=${Process.myUid()} pid=${Process.myPid()}")
        Looper.prepareMainLooper()
        val handler = Handler(Looper.getMainLooper())
        val appUid = runCatching { packageUid(PKG) }.getOrElse { quit("GOAT를 찾지 못했습니다: ${HiddenApi.describe(it)}") }
        val atm = runCatching { asInterface("activity_task", "android.app.IActivityTaskManager") }.getOrNull()
        val getM = atm?.javaClass?.methods?.firstOrNull { it.name == "getCustomDensity" && it.parameterTypes.size == 3 }
        val setM = atm?.javaClass?.methods?.firstOrNull { it.name == "setUserCustomDensity" && it.parameterTypes.size == 4 }
        log("GOAT uid=$appUid · 삼성 함수 ${if (getM != null && setM != null) "있음" else "없음"}")

        val binder = object : Binder() {
            override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
                if (code == INTERFACE_TRANSACTION) return super.onTransact(code, data, reply, flags)
                if (getCallingUid() != appUid) {
                    log("거절: uid ${getCallingUid()}")
                    return false
                }
                data.enforceInterface(DESCRIPTOR)
                try {
                    when (code) {
                        PING -> {
                            reply?.writeNoException()
                            reply?.writeInt(VERSION)
                            reply?.writeInt(if (getM != null && setM != null) 1 else 0)
                        }
                        // 지원하지 않음은 문구 없이 보낸다: 셸 프로세스는 앱 리소스를 못 읽어, 앱 쪽 DensityShell.tx가 화면 언어 문구로 바꾼다
                        GET -> {
                            val pkg = data.readString()!!
                            val user = data.readInt()
                            if (getM == null) throw UnsupportedOperationException()
                            // (패키지, 사용자, 사용자 설정만): true면 사용자가 정한 값만, false면 삼성이 정해 둔 앱별 기본값까지 돌려준다.
                            val v = unwrap { getM.invoke(atm, pkg, user, true) } as Int
                            reply?.writeNoException()
                            reply?.writeInt(v)
                        }
                        SET -> {
                            val pkg = data.readString()!!
                            val user = data.readInt()
                            val dpi = data.readInt()
                            if (setM == null) throw UnsupportedOperationException()
                            require(AppDensityPolicy.isAllowed(dpi)) { "허용되지 않는 값: $dpi" }
                            // 실기기 코드 기준 인자 순서는 (패키지, 사용자, 밀도, 메모). 바뀌면 그 앱을 다시 띄워 바로 적용된다.
                            unwrap { setM.invoke(atm, pkg, user, dpi, "GOAT") }
                            log("바꿈: $pkg → ${if (dpi == 0) "기본" else dpi}")
                            reply?.writeNoException()
                        }
                        EXIT -> {
                            reply?.writeNoException()
                            handler.post { quit("GOAT가 종료를 요청했습니다.") }
                        }
                        GoatShell.EXEC -> exec(data.readString()!!, reply!!)
                        GoatShell.TRANSACT -> {
                            // GOAT가 감싼 시스템 서비스 호출을 셸 권한으로 대신 보낸다. 받은 바이트를 그대로 붙여 원래 호출과 같게 만든다.
                            val target = data.readStrongBinder()
                            val tcode = data.readInt()
                            val tflags = data.readInt()
                            val forward = Parcel.obtain()
                            try {
                                forward.appendFrom(data, data.dataPosition(), data.dataAvail())
                                target.transact(tcode, forward, reply, tflags)
                            } finally {
                                forward.recycle()
                            }
                        }
                        else -> return false
                    }
                } catch (e: Exception) {
                    log("오류: ${HiddenApi.describe(e)}")
                    reply?.writeException(e as? RuntimeException ?: IllegalStateException(HiddenApi.describe(e)))
                }
                return true
            }
        }

        // GOAT의 ShellBridgeProvider를 셸 권한으로 열어 바인더를 건넨다. GOAT가 꺼져 있으면 시스템이 띄운다.
        // Shizuku 대신 쓰므로(판 2) GOAT 프로세스가 시스템에 정리돼도 도우미는 남아 있다가 GOAT가 다시 뜨면 다시 건넨다.
        // 처음 연결부터 실패하면(GOAT 없음) 그대로 끝낸다.
        fun bind(first: Boolean) {
            val provider = runCatching { openProvider() }.getOrElse {
                if (first) quit("GOAT에 연결하지 못했습니다: ${HiddenApi.describe(it)}")
                handler.postDelayed({ bind(false) }, REBIND_MS)
                return
            }
            runCatching { callProvider(provider, Bundle().apply { putBinder("binder", binder) }) }.onFailure {
                if (first) quit("바인더를 전달하지 못했습니다: ${HiddenApi.describe(it)}")
                handler.postDelayed({ bind(false) }, REBIND_MS)
                return
            }
            (provider as IInterface).asBinder().linkToDeath({ handler.postDelayed({ bind(false) }, REBIND_MS) }, 0)
            log(if (first) "연결됨" else "GOAT에 다시 연결됨")
        }
        bind(true)
        Looper.loop()
    }


    /**
     * `sh -c [command]`를 셸 권한으로 띄우고, 입력·출력·오류를 파이프로 GOAT에 넘긴다. 다루기(기다리기·끝내기)는 따로 바인더 하나로.
     * 파이프 한쪽은 이 프로세스가 붙잡아 실제 프로세스와 이어 주고, 다른 쪽은 답장으로 보내며 닫는다.
     */
    private fun exec(command: String, reply: Parcel) {
        val p = ProcessBuilder("sh", "-c", command).start()
        val stdin = ParcelFileDescriptor.createPipe()
        val stdout = ParcelFileDescriptor.createPipe()
        val stderr = ParcelFileDescriptor.createPipe()
        pump(ParcelFileDescriptor.AutoCloseInputStream(stdin[0]), p.outputStream)
        pump(p.inputStream, ParcelFileDescriptor.AutoCloseOutputStream(stdout[1]))
        pump(p.errorStream, ParcelFileDescriptor.AutoCloseOutputStream(stderr[1]))
        val handle = object : Binder() {
            override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
                if (code == INTERFACE_TRANSACTION) return super.onTransact(code, data, reply, flags)
                data.enforceInterface(GoatShell.PROC_DESCRIPTOR)
                val v = when (code) {
                    GoatShell.PROC_WAIT -> p.waitFor()
                    GoatShell.PROC_EXIT_VALUE -> runCatching { p.exitValue() }.getOrDefault(Int.MIN_VALUE)
                    GoatShell.PROC_DESTROY -> 0.also { p.destroy() }
                    GoatShell.PROC_ALIVE -> if (p.isAlive) 1 else 0
                    else -> return false
                }
                reply?.writeNoException()
                reply?.writeInt(v)
                return true
            }
        }
        reply.writeNoException()
        reply.writeStrongBinder(handle)
        stdin[1].writeToParcel(reply, Parcelable.PARCELABLE_WRITE_RETURN_VALUE)
        stdout[0].writeToParcel(reply, Parcelable.PARCELABLE_WRITE_RETURN_VALUE)
        stderr[0].writeToParcel(reply, Parcelable.PARCELABLE_WRITE_RETURN_VALUE)
    }

    private fun pump(from: java.io.InputStream, to: java.io.OutputStream) {
        Thread {
            runCatching { from.use { i -> to.use { o -> i.copyTo(o) } } }
        }.apply { isDaemon = true }.start()
    }

    private fun log(msg: String) = println("[goat_shell] $msg")

    private fun quit(msg: String): Nothing {
        log(msg)
        exitProcess(0)
    }

    private inline fun unwrap(block: () -> Any?): Any? = try {
        block()
    } catch (e: InvocationTargetException) {
        throw (e.targetException as? RuntimeException ?: IllegalStateException(HiddenApi.describe(e)))
    }

    private fun asInterface(service: String, iface: String): Any = HiddenApi.asInterface(iface, HiddenApi.service(service))

    /** IPackageManager.getPackageUid(String, long|int flags, int userId). 판본마다 flags 형이 달라 둘 다 받는다. */
    private fun packageUid(pkg: String): Int {
        val pm = asInterface("package", "android.content.pm.IPackageManager")
        val m = pm.javaClass.methods.first { it.name == "getPackageUid" && it.parameterTypes.size == 3 }
        val flags: Any = if (m.parameterTypes[1] == Long::class.javaPrimitiveType) 0L else 0
        return (m.invoke(pm, pkg, flags, 0) as Int).also { require(it > 0) { "uid 없음" } }
    }

    private fun openProvider(): Any {
        val am = asInterface("activity", "android.app.IActivityManager")
        val m: Method = am.javaClass.methods.first { it.name == "getContentProviderExternal" && it.parameterTypes.size == 4 }
        val holder = m.invoke(am, AUTHORITY, 0, Binder(), "goat_shell")
            ?: error("$AUTHORITY 제공자가 없습니다. GOAT가 설치되어 있는지 확인하세요.")
        return holder.javaClass.getField("provider").get(holder)!!
    }

    /** IContentProvider.call: API 31+은 (AttributionSource, authority, method, arg, extras). */
    private fun callProvider(provider: Any, extras: Bundle) {
        val m = provider.javaClass.methods.first {
            it.name == "call" && it.parameterTypes.size == 5 && it.parameterTypes[0] == AttributionSource::class.java
        }
        val source = AttributionSource.Builder(Process.myUid()).setPackageName("com.android.shell").build()
        m.invoke(provider, source, AUTHORITY, "bind", null, extras)
    }
}

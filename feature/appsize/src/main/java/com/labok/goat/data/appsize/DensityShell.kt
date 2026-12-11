package com.labok.goat.data.appsize

import android.content.Context
import android.os.Build
import android.os.IBinder
import android.os.Parcel
import com.labok.goat.core.R
import com.labok.goat.data.UserId
import com.labok.goat.data.log.LogRepository
import com.labok.goat.data.shizuku.ShizukuAccess
import com.labok.goat.domain.AppDensityPolicy
import com.labok.goat.ui.text.Copy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 앱별 화면 크기 호출 창구. 셸 권한 경로가 둘이다.
 * - Shizuku([ShizukuAccess]): PC 없이 쓰는 기본 경로.
 * - PC 셸 도우미([DensityServer]): 예비 경로. 도우미가 [ShellBridgeProvider]로 바인더를 건네면 연결되고, 끝나면 끊긴다.
 * 도우미가 연결돼 있으면 도우미를, 아니면 Shizuku를 쓴다. 모든 호출은 바인더 통신이라 IO 스레드에서 부른다.
 */
object DensityShell {
    private val binder = MutableStateFlow<IBinder?>(null)

    private val changeCount = MutableStateFlow(0)

    /** 화면 밖(알림창·초기화)에서 값이 바뀔 때마다 1씩 오른다. '앱별 화면 배율 설정' 화면이 보고 다시 읽는다. */
    val changes: StateFlow<Int> = changeCount.asStateFlow()

    /** 화면 밖에서 바꿨음을 알린다. */
    fun notifyChanged() = changeCount.update { it + 1 }

    /** 연결된 PC 셸 도우미의 바인더. 없으면 null. */
    val connected: StateFlow<IBinder?> = binder.asStateFlow()

    fun attach(b: IBinder) {
        runCatching { b.linkToDeath({ binder.compareAndSet(b, null) }, 0) }.onFailure { return }
        binder.value = b
    }

    private fun user() = UserId.current()

    private fun <T> tx(code: Int, write: Parcel.() -> Unit = {}, read: Parcel.() -> T): T {
        val b = binder.value ?: throw IllegalStateException(Copy.text(R.string.appsize_helper_not_connected))
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeInterfaceToken(DensityServer.DESCRIPTOR)
            data.write()
            if (!b.transact(code, data, reply, 0)) throw IllegalStateException(Copy.text(R.string.appsize_helper_rejected))
            try {
                reply.readException()
            } catch (e: UnsupportedOperationException) {
                // 도우미(셸 프로세스)는 앱 리소스를 못 읽어 문구 없이 보낸다: 여기서 화면 언어 문구로 바꾼다
                throw UnsupportedOperationException(Copy.text(R.string.appsize_device_unsupported))
            }
            return reply.read()
        } finally {
            data.recycle()
            reply.recycle()
        }
    }

    private fun helper() = binder.value != null

    /** 이 기기에서 삼성 함수를 찾았는지. */
    fun supported(): Boolean = if (helper()) {
        tx(DensityServer.PING) {
            readInt()
            readInt() == 1
        }
    } else {
        ShizukuAccess.supported()
    }

    private fun raw(pkg: String): Int = if (helper()) {
        tx(DensityServer.GET, {
            writeString(pkg)
            writeInt(user())
        }) { readInt() }
    } else {
        ShizukuAccess.get(pkg, user())
    }

    /**
     * 앱의 현재 화면 크기(dpi). 0이면 시스템 기본.
     * 삼성 읽기 함수는 320을 360으로 돌려준다(실기기 코드: getCustomDensity(…, true)에서 320 → 360). 실제 적용은 320이므로,
     * GOAT가 320으로 바꾼 앱은 기록해 두었다가 360으로 읽히면 320으로 보여 준다.
     */
    fun get(context: Context, pkg: String): Int {
        val v = raw(pkg)
        val mine = prefs(context).getInt(pkg, -1).takeIf { it != -1 }
        val shown = AppDensityPolicy.shown(v, mine)
        // 다른 곳(삼성 설정 등)에서 바뀌었으면 GOAT 기록을 지운다
        if (mine != null && shown != mine) prefs(context).edit().remove(pkg).apply()
        return shown
    }

    /** 앱 화면 크기를 [AppDensityPolicy.STEPS] 중 하나로, 0이면 기본으로 되돌린다. 그 앱은 다시 시작된다. */
    fun set(context: Context, pkg: String, dpi: Int) {
        val via = if (helper()) "PC 도우미" else "Shizuku"
        runCatching {
            if (helper()) {
                tx(DensityServer.SET, {
                    writeString(pkg)
                    writeInt(user())
                    writeInt(dpi)
                }) { }
            } else {
                ShizukuAccess.set(pkg, user(), dpi)
            }
        }.onFailure { LogRepository.from(context).add("앱별 화면 배율 실패: $pkg → ${if (dpi == 0) "기본" else dpi} ($via): ${it.javaClass.simpleName}: ${it.message}") }
            .getOrThrow()
        // 명령이 오류 없이 끝나도 값이 남지 않는 기기가 있다(One UI 9 폰 S25, 사용자 신고 10-19). 다시 읽어 확인하고,
        // 안 바뀌었으면 이 기기(같은 펌웨어)는 받아들이지 않는 것으로 기억해 화면에 '쓸 수 없음'으로 보인다.
        if (dpi != 0) {
            val got = runCatching { raw(pkg) }.getOrNull()
            // 값이 아예 남지 않은(기본으로 읽히는) 경우만 받아들이지 않는 것으로 본다. 다른 값으로 읽히는 건 삼성 읽기 함수의
            // 환산(320 → 360) 같은 차이일 수 있어 폴드에서 잘못 막지 않게 한다
            if (got == 0) {
                LogRepository.from(context).add("앱별 화면 배율: $pkg → $dpi 명령은 끝났지만 값이 남지 않음(읽은 값 $got). 이 기기는 받아들이지 않는 것으로 봄")
                state(context).edit().putString(KEY_REJECTED, Build.FINGERPRINT).apply()
                throw IllegalStateException(REJECTED_MESSAGE)
            }
        }
        LogRepository.from(context).add("앱별 화면 배율: $pkg → ${if (dpi == 0) "기본" else "$dpi dpi"} ($via)")
        prefs(context).edit().apply { if (dpi == 0) remove(pkg) else putInt(pkg, dpi) }.apply()
    }

    // 이전 버전(실험실 시절)과 같은 이름을 유지한다(사용자 기록 보존)
    /** GOAT로 배율을 바꿔 둔 앱 수(홈 화면 표시용). */
    fun savedCount(context: Context): Int = prefs(context).all.size

    private fun prefs(context: Context) = context.getSharedPreferences("lab_app_density", Context.MODE_PRIVATE)

    // 바꾼 앱 목록(prefs)과 섞이지 않게 상태는 따로 둔다(savedCount가 prefs 항목 수를 센다)
    private fun state(context: Context) = context.getSharedPreferences("app_density_state", Context.MODE_PRIVATE)

    private const val KEY_REJECTED = "rejected_fingerprint"
    val REJECTED_MESSAGE: String get() = Copy.text(R.string.appsize_device_unsupported)

    /** 진단 파일용: 연결 방식이 PC 도우미인지. */
    fun viaHelper(): Boolean = helper()

    /** 진단 파일용: GOAT로 바꿔 둔 앱과 값(11-11 미룬 일: 폴드6 유튜브 신고 때 지원 여부를 알 수 없었다). */
    fun savedApps(context: Context): Map<String, Int> = prefs(context).all.mapNotNull { (k, v) -> (v as? Int)?.let { k to it } }.toMap()

    /** 이 펌웨어에서 배율을 바꿔도 값이 남지 않은 적이 있는지. 펌웨어가 바뀌면 다시 시험한다. */
    fun rejected(context: Context) = state(context).getString(KEY_REJECTED, null) == Build.FINGERPRINT

    /** 사용자가 크기를 정해 둔 앱(홈 화면에 아이콘이 있는 앱 중). */
    fun appliedApps(context: Context): List<String> = AppList.launcherApps(context).map { it.pkg }.filter { runCatching { get(context, it) > 0 }.getOrDefault(false) }

    /** 정해 둔 앱을 모두 기본 크기로 되돌린다. 되돌린 앱 수를 돌려준다. */
    /** 지금 배율을 바꿔 둔 앱과 그 값(초기화를 실행 취소할 때 되돌릴 기준). */
    fun snapshot(context: Context): Map<String, Int> =
        AppList.launcherApps(context).mapNotNull { a -> runCatching { get(context, a.pkg) }.getOrNull()?.takeIf { it > 0 }?.let { a.pkg to it } }.toMap()

    /** [snapshot]으로 받아 둔 배율을 다시 건다(초기화 실행 취소). 되돌린 앱 수. */
    fun restore(context: Context, saved: Map<String, Int>): Int = saved.count { (pkg, dpi) -> runCatching { set(context, pkg, dpi) }.isSuccess }.also {
        LogRepository.from(context).add("앱별 화면 배율 초기화 실행 취소: ${it}개 앱을 되돌림")
        notifyChanged()
    }

    fun resetAll(context: Context): Int = appliedApps(context).count { runCatching { set(context, it, 0) }.isSuccess }.also {
        LogRepository.from(context).add("앱별 화면 배율 초기화: ${it}개 앱을 기본으로")
        notifyChanged()
    }
}

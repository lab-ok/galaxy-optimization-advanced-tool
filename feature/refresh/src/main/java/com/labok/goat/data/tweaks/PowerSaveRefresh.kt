package com.labok.goat.data.tweaks

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.labok.goat.data.log.LogRepository
import com.labok.goat.data.shizuku.ShizukuAccess

/**
 * 절전 모드 다듬기(삼성): 절전 모드의 「CPU 속도를 70%로 제한」을 켜면 화면도 60Hz로 묶이는데, 이 묶음만 풀고
 * 절전 중 막히는 백그라운드 네트워크도 허용한다. 갤럭시 갤러리 정보글의 두 명령과 같다.
 * - [PERF] `restricted_device_performance`: 「1,1」이면 CPU 70% 제한은 그대로, 60Hz 묶음은 풀림(글 작성자 설명, 실기 미확인).
 * - [BG] `low_power_back_data_off`: 0이면 절전 중에도 백그라운드 데이터 허용.
 * 둘 다 Global 숨은 설정이라 [RefreshRate]처럼 Shizuku 셸로 쓰고, 처음 바꾸기 전 값을 남겨 끄면 그대로 되돌린다(없던 키는 지운다).
 * 삼성 설정에서 「CPU 속도를 70%로 제한」을 껐다 켜면 60Hz 묶음이 다시 켜진다(글 작성자 설명) — 화면이 다시 읽어 꺼짐으로 보인다.
 */
object PowerSaveRefresh {
    const val PERF = "restricted_device_performance"
    const val BG = "low_power_back_data_off"
    const val UNLOCKED = "1,1"
    private const val PREF = "power_save_refresh"
    private const val RESET_WINDOW_MS = 10 * 60 * 1000L
    private const val RESET_LIMIT = 3
    private val lock = Any()

    enum class Item(val key: String, val onValue: String) { UNLOCK_120(PERF, UNLOCKED), BACKGROUND_DATA(BG, "0") }

    /** 삼성이고 절전 성능 키가 있는 기기에서만 보인다(키가 없으면 이 펌웨어는 다른 방식이다). */
    fun supported(context: Context) = isSamsung() && get(context, PERF) != null

    /**
     * 60Hz 묶음 풀기가 듣지 않는 소프트웨어인지. Android 17(S23·S25+·폴드8 진단)에서는 값이 이미 「1,1」인데도 절전 중 60Hz로 묶였다.
     * GOAT로 켜 둔 적이 있으면 끌 수 있게 [shown]이 계속 보인다.
     */
    fun unlockIneffective(sdk: Int = Build.VERSION.SDK_INT) = sdk >= 37

    /** 화면에 보일 항목인지(시험할 수 있게 뗀 판단). */
    fun shown(item: Item, sdk: Int, changedByGoat: Boolean) = item != Item.UNLOCK_120 || !unlockIneffective(sdk) || changedByGoat

    /** GOAT로 바꾼 항목인지(처음 값을 기억해 두었음). 아니면 끄기가 되돌릴 값을 모른다. */
    fun changedByGoat(context: Context, item: Item) = prefs(context).getBoolean("saved_${item.key}", false)

    /** 시스템이 계속 되돌려 자동 유지를 멈춘 항목인지. 사용자가 다시 켜거나 끄면 풀린다. */
    fun keepStopped(context: Context, item: Item) = prefs(context).getBoolean(stoppedKey(item), false)

    fun isOn(context: Context, item: Item) = get(context, item.key) == item.onValue

    fun get(context: Context, key: String): String? = runCatching { Settings.Global.getString(context.contentResolver, key) }.getOrNull()

    /**
     * [item]을 [on]으로 만들 셸 명령(시험할 수 있게 떼어 둔 판단). 끌 때는 [original](처음 값, 키가 없었으면 null)로 되돌린다.
     * [wasSaved]가 false면(GOAT로 바꾼 적 없음) 끄기는 아무것도 하지 않는다.
     */
    fun plan(item: Item, on: Boolean, wasSaved: Boolean, original: String?): List<String> = when {
        on -> listOf("settings put global ${item.key} ${item.onValue}")
        !wasSaved -> emptyList()
        original == null -> listOf("settings delete global ${item.key}")
        else -> listOf("settings put global ${item.key} $original")
    }

    /** [item]을 켜거나 끈다(Shizuku 셸, 작업 스레드). 쓰고 나서 다시 읽어 확인한다. 성공하면 true. */
    fun set(context: Context, item: Item, on: Boolean): Boolean = synchronized(lock) {
        val p = prefs(context)
        val savedFlag = "saved_${item.key}"
        if (on && !p.getBoolean(savedFlag, false)) {
            p.edit().putBoolean(savedFlag, true).apply { get(context, item.key)?.let { putString(item.key, it) } }.apply()
        }
        // 끄기는 자동 유지부터 푼다. 확인이 실패해도 유지 감지가 되돌린 값을 「삼성이 풀었다」로 보고 다시 걸지 않게 한다
        if (!on) p.edit().putBoolean(wantKey(item), false).apply()
        val wasSaved = p.getBoolean(savedFlag, false)
        val original = p.getString(item.key, null)
        val cmds = plan(item, on, wasSaved, original)
        val log = LogRepository.from(context)
        if (cmds.isEmpty()) {
            log.add("PowerSaveRefresh: ${item.name} off — never changed by GOAT, left as is")
            return false
        }
        val r = ShizukuAccess.shell(cmds.joinToString(" && "))
        val now = get(context, item.key)
        val ok = r?.ok == true && verified(item, on, now)
        if (!on && ok) p.edit().remove(savedFlag).remove(item.key).apply()
        // 사용자가 켜 둔 상태를 기억해, 삼성 쪽에서 풀리면 다시 건다([PowerSaveKeepWorker])
        if (on && ok) p.edit().putBoolean(wantKey(item), true).apply()
        PowerSaveKeepWorker.sync(context)
        log.add(
            "PowerSaveRefresh: ${item.name} ${if (on) "on" else "off"} -> $now" + when {
                r == null -> " failed (Shizuku not connected)"
                !ok -> " failed (${r.err.ifBlank { "value differs" }.take(80)})"
                else -> ""
            }
        )
        return ok
    }


    /**
     * 쓴 뒤 다시 읽은 값이 성공인지(시험할 수 있게 뗀 판단). 켜기는 켠 값과 같아야 하고, 끄기는 켠 값만 아니면 된다.
     * 삼성 펌웨어가 되돌린 값을 곧바로 고쳐 쓰는 일이 있어(S23 Android 17 진단: 되돌린 직후 다른 값) 처음 값과 같은지는 보지 않는다.
     */
    fun verified(item: Item, on: Boolean, now: String?) = if (on) now == item.onValue else now != item.onValue

    private fun wantKey(item: Item) = "want_${item.key}"

    /** 켜 둔 항목이 하나라도 있는지(유지 감지가 필요한지). */
    fun keepNeeded(context: Context) = Item.entries.any { prefs(context).getBoolean(wantKey(it), false) }

    /**
     * 풀렸으면 다시 걸 값(시험할 수 있게 뗀 판단). 켜 둔 항목만, 지금 값이 다를 때만.
     * 60Hz 풀기는 CPU 70% 제한이 아직 켜져 있을 때(값이 「1,」로 시작)만 다시 건다 — 사용자가 70% 제한 자체를 끈 것이면 그 선택을 따른다.
     */
    fun reapplyTarget(item: Item, want: Boolean, now: String?): Boolean = when {
        !want || now == item.onValue -> false
        item == Item.UNLOCK_120 -> now?.startsWith("1,") == true
        else -> true
    }

    private fun stoppedKey(item: Item) = "stopped_${item.key}"
    private fun resetsKey(item: Item) = "resets_${item.key}"

    /** 최근 [RESET_WINDOW_MS] 안에 되돌려진 시각만 남긴다([now] 포함, 시계가 뒤로 간 기록은 버린다). */
    fun recentResets(before: List<Long>, now: Long) = before.filter { now - it in 0 until RESET_WINDOW_MS } + now

    /** 자동 유지를 멈출지: 짧은 시간에 [RESET_LIMIT]번 되돌려지면 이 기기는 값을 유지하지 않는 것으로 본다. */
    fun shouldStop(resets: List<Long>) = resets.size >= RESET_LIMIT

    /** 사용자가 직접 켜거나 끌 때 부른다: 되돌림 기록과 멈춤 표시를 지우고 새로 시작한다. */
    fun setByUser(context: Context, item: Item, on: Boolean): Boolean {
        prefs(context).edit().remove(stoppedKey(item)).remove(resetsKey(item)).apply()
        return set(context, item, on)
    }

    /**
     * 켜 둔 설정이 삼성 쪽에서 풀렸으면 다시 건다(작업 스레드, Shizuku·GOAT 도우미가 없으면 넘어간다).
     * 폴드8(Android 17)은 백그라운드 데이터 값을 몇 초마다 되돌려 끝없이 반복됐으므로, 잦으면 멈추고 화면에서 알린다.
     */
    fun restoreIfReset(context: Context) {
        if (!ShizukuAccess.available()) return
        Item.entries.forEach { item ->
            if (reapplyTarget(item, prefs(context).getBoolean(wantKey(item), false), get(context, item.key))) {
                val p = prefs(context)
                val before = p.getString(resetsKey(item), null)?.split(',')?.mapNotNull { it.toLongOrNull() }.orEmpty()
                val resets = recentResets(before, System.currentTimeMillis())
                if (shouldStop(resets)) {
                    p.edit().putBoolean(wantKey(item), false).putBoolean(stoppedKey(item), true).remove(resetsKey(item)).apply()
                    LogRepository.from(context).add("PowerSaveRefresh: ${item.name} was reset ${resets.size} times in a short time, auto keep stopped")
                } else {
                    p.edit().putString(resetsKey(item), resets.joinToString(",")).apply()
                    LogRepository.from(context).add("PowerSaveRefresh: ${item.name} was reset by the system, re-applying")
                    set(context, item, true)
                }
            }
        }
    }

    private fun isSamsung() = Build.MANUFACTURER.equals("samsung", ignoreCase = true)

    private fun prefs(context: Context) = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
}

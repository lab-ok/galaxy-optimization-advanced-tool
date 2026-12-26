package com.labok.goat.feature.statusbar

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.labok.goat.data.log.LogRepository
import com.labok.goat.data.shizuku.ShizukuAccess
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo

/**
 * 상단바 숨기기 입력 도우미(접근성 서비스). 숨기기 창이 포커스를 쥔 동안 다른 앱의 입력란이 눌리면 포커스를 바로 넘기고
 * 그 입력란을 다시 눌러 첫 누름에 키보드가 뜨게 한다. 입력란인지만 보고 화면 글자는 읽지 않는다.
 * 1.27.0에서 상단바 제스처 서비스가 하던 일인데, 1.49.0에서 그 서비스를 지우며 함께 빠져 두세 번 눌러야 했다
 *. Android 17은 입력 기록(dumpsys input)에서 누른 좌표를 지워 좌표로 다시 누를 수도 없다(1.55.2 실측).
 */
class StatusBarInputService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString() ?: return
            // 키보드와 시스템 창은 앱 화면이 아니다: 세면 같은 앱을 새 화면으로 잘못 보고 거듭 비킨다
            if (StatusBarHider.on.value && pkg != packageName && pkg != SYSTEM_UI && pkg != keyboardPackage()) {
                StatusBarHider.onWindowOpened(this, "$pkg/${event.className}") { focusedInput()?.packageName?.toString() == pkg }
            }
            return
        }
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_CLICKED && event.eventType != AccessibilityEvent.TYPE_VIEW_FOCUSED) return
        if (!StatusBarHider.on.value || event.packageName == packageName) return
        val node = event.source
        if (node == null) {
            // 실기에서 원인을 볼 수 있게 남긴다(입력란 누름마다 한 줄이라 숨기기 창이 포커스를 쥔 동안만)
            if (StatusBarHider.holdingFocus) LogRepository.from(this).add("상단바 숨기기: 입력 도우미가 누른 곳을 읽지 못함(${event.packageName})")
            // 누른 곳은 못 읽어도, 그 앱에서 초점을 가진 입력란은 창 목록에서 찾을 수 있다
            if (StatusBarHider.holdingFocus && StatusBarFocus.mayBeInput(event.eventType == AccessibilityEvent.TYPE_VIEW_FOCUSED, event.className?.toString())) {
                val input = focusedInput() ?: return
                if (input.packageName?.toString() == event.packageName?.toString()) StatusBarHider.yieldForInput(this) { retapFocusedInput() }
            }
            return
        }
        if (!node.isEditable) return
        StatusBarHider.yieldForInput(this) {
            node.refresh()
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
    }

    override fun onInterrupt() = Unit

    private fun keyboardPackage() =
        Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)?.substringBefore('/')

    /** 초점을 가진 입력란. 숨기기 창이 활성 창인 동안에도 찾도록 모든 창을 본다. */
    private fun focusedInput(): AccessibilityNodeInfo? = windows.orEmpty()
        .filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION }
        .sortedByDescending { it.isFocused }
        .firstNotNullOfOrNull { w -> w.root?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?.takeIf { it.isEditable } }

    /** 초점을 가진 입력란을 한 번 눌러 키보드를 띄운다. 이미 키보드가 열려 있거나 입력란이 없으면 아무것도 하지 않는다. */
    private fun retapFocusedInput() {
        if (windows.orEmpty().any { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }) return
        val input = focusedInput()
        val ok = input?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
        LogRepository.from(this).add(
            "StatusBarHider: " + when {
                input == null -> "focus yielded, but no focused text field found"
                ok -> "tapped the text field again (${input.packageName})"
                else -> "could not tap the text field again (${input.packageName})"
            }
        )
    }

    companion object {
        /** 연결된 서비스(없으면 null). */
        @Volatile private var instance: StatusBarInputService? = null

        /** 포커스를 앱에 넘긴 뒤 초점을 가진 입력란을 다시 누른다(메인 스레드). 도우미가 연결돼 있지 않으면 넘어간다. */
        fun retap() {
            instance?.let { s -> runCatching { s.retapFocusedInput() } }
        }

        private const val SYSTEM_UI = "com.android.systemui"
        private const val LEGACY = "com.labok.goat/com.labok.goat.data.lab.StatusBarInputService"

        fun component(context: Context) = ComponentName(context, StatusBarInputService::class.java)

        /** 접근성 설정에 켜져 있는지. */
        fun enabled(context: Context): Boolean {
            val list = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
            return list.split(':').any { ComponentName.unflattenFromString(it) == component(context) }
        }

        /** 시스템 설정 권한으로 켜거나 끈다. 성공하면 true. */
        fun setEnabled(context: Context, on: Boolean): Boolean = runCatching {
            val r = context.contentResolver
            val c = component(context)
            val others = Settings.Secure.getString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
                // 1.56.0까지의 이름(앱 모듈 data.lab)으로 남은 등록도 함께 지운다
                .split(':').filter { it.isNotBlank() && ComponentName.unflattenFromString(it) != c && it != LEGACY }
            Settings.Secure.putString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, (if (on) others + c.flattenToString() else others).joinToString(":"))
            if (on) Settings.Secure.putInt(r, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
            enabled(context) == on
        }.getOrDefault(false).also { ok ->
            LogRepository.from(context).add("상단바 숨기기: 입력 도우미 ${if (on) "켬" else "끔"}${if (ok) "" else " 실패"}")
        }
    }
}

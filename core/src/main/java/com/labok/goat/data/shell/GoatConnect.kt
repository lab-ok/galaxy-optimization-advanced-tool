package com.labok.goat.data.shell

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import kotlin.concurrent.thread

/**
 * 「Shizuku 없이 연결」 단추가 하는 일. 이미 페어링한 폰이면 바로 도우미를 띄우고, 처음이면 연결 안내 서비스를 띄운다.
 * 안내 서비스(앱 모듈의 PairingService)는 Wi-Fi·개발자 옵션·무선 디버깅·페어링 창을 차례로 살펴, 지금 필요한 화면을 열고
 * 할 일 한 가지만 알림으로 알린다. 사용자가 그 단계를 마치면 스스로 알아차리고 다음 단계로 넘어간다.
 */
object GoatConnect {
    private const val PAIRING_SERVICE = "com.labok.goat.background.PairingService"

    fun begin(context: Context, onResult: (Boolean) -> Unit = {}) {
        val app = context.applicationContext
        thread(name = "goat-connect") {
            if (GoatAdb.paired(app) && GoatAdb.startHelper(app)) {
                onResult(true)
                return@thread
            }
            runCatching { app.startForegroundService(Intent().setClassName(app, PAIRING_SERVICE)) }
            onResult(false)
        }
    }

    /**
     * 무선 디버깅 화면을 곧바로 여는 인텐트. 빠른 설정의 「무선 디버깅」 개발자 타일을 길게 누를 때 쓰는 경로라
     * 개발자 옵션 목록을 거치지 않는다(AOSP 설정 기준). 받는 화면이 없으면 개발자 옵션을 연다.
     */
    fun wirelessDebuggingIntent(context: Context): Intent {
        val direct = Intent("android.service.quicksettings.action.QS_TILE_PREFERENCES")
            .setClassName("com.android.settings", "com.android.settings.Settings\$DevelopmentSettingsDashboardActivity")
            .putExtra(Intent.EXTRA_COMPONENT_NAME, ComponentName("com.android.settings", "com.android.settings.development.qstile.DevelopmentTiles\$WirelessDebugging"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return if (direct.resolveActivity(context.packageManager) != null) direct
        else Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

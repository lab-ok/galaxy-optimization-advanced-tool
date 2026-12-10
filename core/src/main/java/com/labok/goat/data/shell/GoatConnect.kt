package com.labok.goat.data.shell

import android.content.Context
import android.content.Intent
import android.provider.Settings
import kotlin.concurrent.thread

/**
 * 「Shizuku 없이 연결」 단추가 하는 일. 이미 페어링한 폰이면 바로 도우미를 띄우고, 처음이면 페어링 코드 알림을 띄운 뒤
 * 개발자 옵션(무선 디버깅이 있는 화면)을 연다. 알림 서비스는 앱 모듈에 있어 이름으로 부른다.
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
            runCatching { app.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            onResult(false)
        }
    }
}

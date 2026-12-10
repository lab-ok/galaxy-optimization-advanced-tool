package com.labok.goat.background

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.RemoteInput
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import com.labok.goat.R
import com.labok.goat.data.shell.GoatAdb
import com.labok.goat.ui.text.Copy
import kotlin.concurrent.thread

/**
 * GOAT 자체 연결(Shizuku 없이)의 페어링 알림. 사용자가 설정의 「무선 디버깅 → 페어링 코드로 기기 페어링」 창을 띄운 채
 * 이 알림에 6자리 코드를 적으면 [GoatAdb.pair]로 짝을 맺고, 이어서 [GoatAdb.startHelper]로 셸 도우미를 띄운다.
 * 페어링 창을 닫으면 페어링 포트가 사라지므로 코드 입력은 알림(원격 입력)으로 받는다(Shizuku와 같은 방식).
 */
class PairingService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        channel()
        val code = intent?.let { RemoteInput.getResultsFromIntent(it)?.getCharSequence(KEY_CODE)?.toString() }
        if (code.isNullOrBlank()) {
            show(waiting())
            return START_NOT_STICKY
        }
        show(status(Copy.text(R.string.goat_pair_working), ongoing = true))
        thread(name = "goat-pair") {
            val ok = GoatAdb.pair(this, code) && GoatAdb.startHelper(this)
            val n = status(Copy.text(if (ok) R.string.goat_pair_done else R.string.goat_pair_failed), ongoing = false)
            stopForeground(STOP_FOREGROUND_DETACH)
            getSystemService(NotificationManager::class.java).notify(NOTIFY_ID, n)
            if (!ok) show(waiting()) else stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun show(n: Notification) {
        startForeground(NOTIFY_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
    }

    private fun waiting(): Notification {
        val input = RemoteInput.Builder(KEY_CODE).setLabel(Copy.text(R.string.goat_pair_input_hint)).build()
        val reply = PendingIntent.getForegroundService(
            this, 1, Intent(this, PairingService::class.java),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val action = Notification.Action.Builder(null, Copy.text(R.string.goat_pair_input_label), reply).addRemoteInput(input).build()
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_goat)
            .setContentTitle(Copy.text(R.string.goat_pair_title))
            .setContentText(Copy.text(R.string.goat_pair_text))
            .setStyle(Notification.BigTextStyle().bigText(Copy.text(R.string.goat_pair_text)))
            .setOngoing(true)
            .addAction(action)
            .build()
    }

    private fun status(text: String, ongoing: Boolean): Notification = Notification.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_goat)
        .setContentTitle(Copy.text(R.string.goat_pair_title))
        .setContentText(text)
        .setOngoing(ongoing)
        .setAutoCancel(!ongoing)
        .build()

    private fun channel() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, Copy.text(R.string.goat_pair_channel), NotificationManager.IMPORTANCE_HIGH)
        )
    }

    companion object {
        private const val CHANNEL_ID = "goat_pairing"
        private const val NOTIFY_ID = 7411
        private const val KEY_CODE = "code"

        /** 페어링 코드 입력 알림을 띄운다. */
        fun start(context: Context) {
            context.startForegroundService(Intent(context, PairingService::class.java))
        }
    }
}

package com.labok.goat.background

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.RemoteInput
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.IBinder
import android.provider.Settings
import com.labok.goat.R
import com.labok.goat.data.log.LogRepository
import com.labok.goat.data.shell.GoatAdb
import com.labok.goat.data.shell.GoatConnect
import com.labok.goat.data.shell.GoatShell
import com.labok.goat.ui.MainActivity
import com.labok.goat.ui.text.Copy
import kotlin.concurrent.thread

/**
 * GOAT 자체 연결(Shizuku 없이) 안내. 사용자가 무선 디버깅이라는 과정을 몰라도 되도록, 지금 필요한 단계 하나만 알림으로 알리고
 * 그 단계의 설정 화면을 연다. 단계를 마치면(설정 값이 바뀌거나 페어링 창이 뜨면) 스스로 알아차리고 다음 단계로 넘어간다.
 *
 * 1. Wi-Fi 연결 → 2. 개발자 옵션 → 3. 무선 디버깅 → 4. 「페어링 코드로 기기 페어링」 창 → 5. 알림에 6자리 코드 입력.
 * 시스템 설정 권한(WRITE_SECURE_SETTINGS)이 이미 있으면 3단계(무선 디버깅)는 GOAT가 직접 켜서 건너뛴다.
 * 페어링 창이 떠 있는 동안만 페어링 포트가 열려 있으므로 코드 입력은 화면을 떠나지 않는 알림(원격 입력)으로 받는다.
 * 앱이 뒤에 있으면 Android가 서비스의 화면 열기를 막을 수 있어, 알림을 누르면 그 단계의 화면이 열리게도 해 둔다.
 */
class PairingService : Service() {
    private enum class Step { WIFI, DEVELOPER, WIRELESS, PAIR, CODE }

    @Volatile private var running = false
    @Volatile private var pairing = false
    @Volatile private var step: Step? = null
    @Volatile private var triedHelper = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        channel()
        val code = intent?.let { RemoteInput.getResultsFromIntent(it)?.getCharSequence(KEY_CODE)?.toString() }
        if (!code.isNullOrBlank()) {
            pair(code)
            return START_NOT_STICKY
        }
        if (!running) guide()
        return START_NOT_STICKY
    }

    /** 단계를 살피는 고리. 10분이 지나거나 연결되면 끝낸다. */
    private fun guide() {
        running = true
        step = null
        triedHelper = false
        show(status(Copy.text(R.string.goat_pair_working), ongoing = true))
        thread(name = "goat-guide") {
            val log = LogRepository.from(this)
            val until = System.currentTimeMillis() + GUIDE_MS
            while (running && System.currentTimeMillis() < until) {
                if (GoatShell.ready()) break
                if (!pairing) {
                    val next = current()
                    if (next != step) {
                        step = next
                        log.add("GOAT connect guide: step $next")
                        show(stepNotice(next), alert = true)
                        open(next)
                    }
                }
                Thread.sleep(if (step == Step.PAIR) 300 else 800)
            }
            running = false
            if (!pairing) {
                if (GoatShell.ready()) done() else {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
    }

    /** 지금 해야 할 단계. 권한이 있으면 무선 디버깅은 직접 켠다. */
    private fun current(): Step {
        if (!onWifi()) return Step.WIFI
        val canWrite = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
        // 개발자 옵션은 사용자가 「빌드번호」로 켜야 한다. 설정 값만 바꾸면 설정 앱의 개발자 옵션 화면이 꺼진 채로 남아
        // 무선 디버깅 화면을 열 수 없다(에뮬레이터 실측: 개발자 옵션 화면 컴포넌트가 비활성으로 남음).
        if (!GoatAdb.developerOn(this)) return Step.DEVELOPER
        if (!GoatAdb.wirelessOn(this) && !(canWrite && GoatAdb.enableWireless(this))) return Step.WIRELESS
        // 이미 페어링한 폰이면 코드 없이 바로 붙어 본다(재설치 없이 다시 연결할 때)
        if (GoatAdb.paired(this) && !triedHelper) {
            triedHelper = true
            if (GoatAdb.startHelper(this)) return step ?: Step.PAIR
        }
        return if (GoatAdb.pairingDialogOpen(this)) Step.CODE else if (step == Step.CODE) Step.CODE else Step.PAIR
    }

    /** 그 단계의 설정 화면을 연다. 앱이 뒤에 있어 막히면 알림을 눌러 열 수 있다. */
    private fun open(s: Step) {
        val intent = screen(s) ?: return
        runCatching { startActivity(intent) }
    }

    private fun screen(s: Step): Intent? = when (s) {
        Step.WIFI -> Intent(Settings.Panel.ACTION_WIFI)
        Step.DEVELOPER -> Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
        Step.WIRELESS, Step.PAIR -> GoatConnect.wirelessDebuggingIntent(this)
        Step.CODE -> null
    }?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun pair(code: String) {
        if (pairing) return
        pairing = true
        show(status(Copy.text(R.string.goat_pair_working), ongoing = true))
        thread(name = "goat-pair") {
            val ok = GoatAdb.pair(this, code) && GoatAdb.startHelper(this)
            pairing = false
            if (ok) {
                running = false
                done()
            } else {
                show(codeNotice(failed = true), alert = true)
                if (!running) guide()
            }
        }
    }

    /** 연결 완료 알림(누르면 GOAT로 돌아간다)을 남기고 끝낸다. */
    private fun done() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        val back = PendingIntent.getActivity(
            this, 2, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = base(Copy.text(R.string.goat_pair_done_title), Copy.text(R.string.goat_pair_done))
            .setContentIntent(back)
            .setAutoCancel(true)
            .build()
        getSystemService(NotificationManager::class.java).notify(NOTIFY_ID, n)
        runCatching { startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        stopSelf()
    }

    private fun stepNotice(s: Step): Notification {
        if (s == Step.CODE) return codeNotice(failed = false)
        val (title, text) = when (s) {
            Step.WIFI -> R.string.goat_guide_wifi_title to R.string.goat_guide_wifi_text
            Step.DEVELOPER -> R.string.goat_guide_dev_title to R.string.goat_guide_dev_text
            Step.WIRELESS -> R.string.goat_guide_wireless_title to R.string.goat_guide_wireless_text
            else -> R.string.goat_guide_pair_title to R.string.goat_guide_pair_text
        }
        val b = base(Copy.text(title), Copy.text(text)).setOngoing(true)
        screen(s)?.let { b.setContentIntent(PendingIntent.getActivity(this, 10 + s.ordinal, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)) }
        return b.build()
    }

    private fun codeNotice(failed: Boolean): Notification {
        val input = RemoteInput.Builder(KEY_CODE).setLabel(Copy.text(R.string.goat_pair_input_hint)).build()
        val reply = PendingIntent.getForegroundService(
            this, 1, Intent(this, PairingService::class.java),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val action = Notification.Action.Builder(null, Copy.text(R.string.goat_pair_input_label), reply).addRemoteInput(input).build()
        val text = Copy.text(if (failed) R.string.goat_pair_failed else R.string.goat_guide_code_text)
        return base(Copy.text(R.string.goat_guide_code_title), text)
            .setOngoing(true)
            .addAction(action)
            .build()
    }

    private fun status(text: String, ongoing: Boolean): Notification =
        base(Copy.text(R.string.goat_pair_title), text).setOngoing(ongoing).setAutoCancel(!ongoing).build()

    private fun base(title: String, text: String): Notification.Builder = Notification.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_goat)
        .setContentTitle(title)
        .setContentText(text)
        .setStyle(Notification.BigTextStyle().bigText(text))
        .setCategory(Notification.CATEGORY_STATUS)

    /** 알림을 바꾼다. [alert]면 단계가 바뀐 것이라 화면 위에 잠깐 띄워(헤드업) 알아차리게 한다. */
    private fun show(n: Notification, alert: Boolean = false) {
        if (alert) n.flags = n.flags and Notification.FLAG_ONLY_ALERT_ONCE.inv() else n.flags = n.flags or Notification.FLAG_ONLY_ALERT_ONCE
        runCatching { startForeground(NOTIFY_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE) }
    }

    private fun onWifi(): Boolean = runCatching {
        val cm = getSystemService(ConnectivityManager::class.java)
        cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true ||
            cm.allNetworks.any { cm.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true }
    }.getOrDefault(true)

    override fun onDestroy() {
        running = false
        super.onDestroy()
    }

    private fun channel() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, Copy.text(R.string.goat_pair_channel), NotificationManager.IMPORTANCE_HIGH)
        )
    }

    companion object {
        private const val CHANNEL_ID = "goat_pairing"
        private const val NOTIFY_ID = 7411
        private const val KEY_CODE = "code"
        private const val GUIDE_MS = 10 * 60 * 1000L

        /** 연결 안내를 시작한다. */
        fun start(context: Context) {
            context.startForegroundService(Intent(context, PairingService::class.java))
        }
    }
}

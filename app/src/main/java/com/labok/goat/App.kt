package com.labok.goat

import com.labok.goat.data.appsize.AppUsage
import android.content.pm.PackageManager
import android.Manifest
import com.labok.goat.data.tweaks.PowerSaveKeepWorker
import com.labok.goat.data.appsize.DensityShell
import com.labok.goat.data.log.DiagnosticReport
import com.labok.goat.ui.nav.NavItem
import com.labok.goat.ui.nav.FeatureSupport
import com.labok.goat.data.lab.UsageTally
import com.labok.goat.background.GoatService
import com.labok.goat.ui.MainActivity
import com.labok.goat.data.lab.MemoShare
import com.labok.goat.feature.statusbar.StatusBarHider
import android.app.Application
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.UserManager
import androidx.core.content.ContextCompat
import com.labok.goat.data.appsize.AppDensityNotifier
import com.labok.goat.data.camera.CameraMute
import com.labok.goat.data.display.DpiManager
import com.labok.goat.data.lab.AutoFlex
import com.labok.goat.data.lab.LabUnlock
import com.labok.goat.data.lab.QsGrid
import com.labok.goat.data.lab.RemovedLabCleanup
import com.labok.goat.data.lab.UsageArchive
import com.labok.goat.data.lab.VolumeRotate
import com.labok.goat.data.log.CrashRecorder
import com.labok.goat.data.log.LogRepository
import com.labok.goat.data.rotate.PowerRotate
import com.labok.goat.data.rotate.ShakeRotate
import com.labok.goat.data.settings.SettingsRepository
import com.labok.goat.data.shizuku.ShizukuAccess
import com.labok.goat.data.shizuku.ShizukuNotice
import com.labok.goat.data.tweaks.AnimationKeepWorker
import com.labok.goat.data.tweaks.AnimationSpeed
import com.labok.goat.data.tweaks.Doze
import com.labok.goat.data.tweaks.ForceDark
import com.labok.goat.data.tweaks.Gos
import com.labok.goat.data.tweaks.Resolution
import com.labok.goat.data.update.OtherUserCleanup
import com.labok.goat.ui.liquid.UiGoat
import com.labok.goat.ui.liquid.UiHaptics
import com.labok.goat.ui.liquid.UiInk
import com.labok.goat.ui.liquid.UiMotion
import com.labok.goat.ui.nav.NewBadge
import com.labok.goat.ui.text.Copy

class App : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // 기능·공통 모듈은 BuildConfig를 볼 수 없어, 다른 구성요소(제공자 포함)보다 먼저 빌드 정보를 넣어 둔다
        AppBuild.versionName = BuildConfig.VERSION_NAME
        AppBuild.versionCode = BuildConfig.VERSION_CODE
        AppBuild.lab = BuildConfig.LAB
    }

    override fun onCreate() {
        super.onCreate()
        // 공통 문구를 리소스(언어별)에서 읽게 한다. 다른 무엇보다 먼저(크래시 기록·부팅 처리도 문구를 쓴다)
        Copy.lookup = resources::getString
        // 실험실 펀치홀 띠 색(11-28 메일): 프로세스가 다시 뜨면 띠를 다시 덮는다
        runCatching { com.labok.goat.data.lab.PunchBand.apply(this) }
        // 기능 모듈이 앱에 부탁하는 일(첫 화면, 상주 서비스, 볼륨 키 세기, 앱별 배율 알림 덧붙임, 기능 지원 여부)
        AppHooks.mainActivity = MainActivity::class.java
        AppHooks.syncService = { GoatService.sync(it) }
        AppHooks.countVolume = { UsageTally.countVolume(it) }
        AppHooks.densityNoteExtras = { ctx ->
            listOfNotNull(
                Copy.text(R.string.appsize_notif_shake_on).takeIf { ShakeRotate.enabled(ctx) },
                Copy.text(R.string.appsize_notif_flex_on).takeIf { AutoFlex.enabled(ctx) }
            ).joinToString(" · ").ifBlank { null }
        }
        AppHooks.savedAppDensityCount = { DensityShell.savedCount(it) }
        AppHooks.diagnosticReport = { DiagnosticReport.build(it) }
        AppHooks.shizukuNoticeUpdate = { ShizukuNotice.update(it) }
        AppHooks.featureSupport = { ctx, name, ok -> runCatching { FeatureSupport.note(ctx, NavItem.valueOf(name), ok) } }
        // 실험실을 열고 닫을 때: 전사문 저장 공유 메뉴, 처음 열면 사용 통계 보관 예약
        LabUnlock.onChange = { ctx, open, first ->
            MemoShare.setShareTarget(ctx, open)
            if (first) UsageArchive.schedule(ctx)
        }
        // Shizuku 연결·끊김 때 할 일(공통 모듈은 기능을 모르므로 여기서 이어 준다)
        ShizukuAccess.addListener { app, before, now ->
            ShizukuNotice.update(app)
            if (PowerRotate.enabled(app) && before != now) GoatService.sync(app)
            if (now == ShizukuAccess.State.READY && before != ShizukuAccess.State.READY) {
                StatusBarHider.onShizukuReady(app)
                // 연결되는 순간 시스템 설정 권한·사용 기록 접근을 스스로 받는다. 예전에는 권한 안내 시트를 열어 두었을 때만 받아,
                // Shizuku 화면에서 연결한 사람이 「시스템 설정 권한」 안내를 한 번 더 거쳐야 했다(261211 전체 검수)
                Thread {
                    runCatching {
                        if (app.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) != PackageManager.PERMISSION_GRANTED) ShizukuAccess.grantSecureSettings(app)
                        if (!AppUsage.hasAccess(app)) ShizukuAccess.grantUsageAccess(app)
                    }
                }.start()
            }
            if (before == ShizukuAccess.State.READY && now != ShizukuAccess.State.READY) StatusBarHider.onShizukuLost(app)
        }
        CrashRecorder.install(this)
        // 부팅 직후 잠금 해제 전(Direct Boot)에는 부팅 수신기 때문에 앱이 먼저 뜨는데, 이때 일반 저장소(설정)는 열 수 없어
        // 아래 초기화가 'credential encrypted storage' 예외로 앱을 죽였다(10-17 실기기 크래시). 잠금이 풀린 뒤에 한 번 한다.
        if (getSystemService(UserManager::class.java)?.isUserUnlocked == false) {
            ContextCompat.registerReceiver(
                this,
                object : BroadcastReceiver() {
                    override fun onReceive(context: Context, intent: Intent) {
                        runCatching { unregisterReceiver(this) }
                        initUnlocked()
                    }
                },
                IntentFilter(Intent.ACTION_USER_UNLOCKED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            return
        }
        initUnlocked()
    }

    /** 일반 저장소가 열린 뒤의 초기화(설정 읽기, 감시 시작 등). */
    private fun initUnlocked() {
        // 앱 설정의 UI 낭창거림을 첫 화면 전에 읽는다
        UiMotion.load(this)
        UiHaptics.load(this)
        UiInk.load(this)
        UiGoat.load(this)
        NewBadge.load(this)
        LabUnlock.load(this)
        // 사용 통계: 지난날 기록을 하루 두 번 저장한다(Android 사용 기록은 며칠만 남는다)
        runCatching { UsageArchive.schedule(this) }
        // 볼륨 버튼 회전: 강제 종료로 접근성 서비스가 빠졌으면 다시 켠다
        runCatching { VolumeRotate.restoreIfWanted(this) }
        // 예전 실험실 빠른 설정 격자가 바꿔 둔 설정이 남아 있으면 되돌린다(1.15.3에서 실험을 접음)
        Thread { runCatching { QsGrid.restoreLeftovers(this) } }.start()
        // 1.17.8의 실험실 '충전 실측 용량'을 뺐다(1.17.9): 켜 두었던 기록과 알림 채널을 지운다
        Thread {
            runCatching {
                deleteSharedPreferences("charge_meter")
                getSystemService(NotificationManager::class.java).deleteNotificationChannel("charge_meter_quiet")
            }
        }.start()
        // 애니메이션 속도 유지 감지를 건다(고른 값이 있고 유지가 켜져 있을 때)
        runCatching {
            AnimationSpeed.seedIfMissing(this)
            AnimationKeepWorker.sync(this)
            PowerSaveKeepWorker.sync(this)
        }
        // 기본값으로 풀린 사이 앱이 멈춰 있었으면(강제 종료 등) 바뀜 감지가 지나가 버리므로, 앱이 뜰 때 한 번 직접 확인한다(1.17.5 전수 점검)
        Thread { runCatching { AnimationSpeed.restoreIfReset(this) } }.start()
        DpiManager.exemptHiddenApis()
        // Shizuku가 켜지며(재부팅 뒤 자동 시작 포함) GOAT에 바인더를 건네면, 옵션에 따라 무선 디버깅을 끈다
        // 연결이 끊기면 알리도록 늘 지켜본다(11-08). 예전에는 '무선 디버깅 끄기'를 켠 경우에만 지켜봤다
        ShizukuAccess.watch(this)
        // 재부팅 뒤 Shizuku가 스스로 켜지지 않은 경우 등: 2분 지나도 연결이 없고 Shizuku가 필요한 기능이 켜져 있으면 알린다
        android.os.Handler(mainLooper).postDelayed({
            runCatching {
                ShizukuAccess.refresh()
                if (ShizukuAccess.status.value != ShizukuAccess.State.READY) LogRepository.from(this).add("Shizuku가 연결되지 않음(앱 시작 2분 뒤 ${ShizukuAccess.status.value})")
                ShizukuNotice.update(this)
            }
        }, 120_000)
        // 배율을 바꿔 삼성이 GOAT를 닫았다가 다시 열린 경우 등: 켜 둔 알림창 배율 조절을 다시 띄운다
        AppDensityNotifier.start(this)
        ShakeRotate.start(this)
        if (PowerRotate.enabled(this)) GoatService.sync(this)
        // 실험실 위스퍼 음성 입력: 켜 두었으면 상주 서비스가 입력기 바뀜을 지켜보게 한다(앱이 다시 뜬 뒤에도)
        if (com.labok.goat.data.lab.VoiceRedirect.enabled(this)) runCatching { com.labok.goat.background.GoatService.sync(this) }
        // 카메라 촬영음 끄기: 재부팅·업데이트로 돌아오면 Shizuku가 연결될 때 다시 끈다
        CameraMute.watch(this)
        // GOS 끄기: 재부팅·업데이트로 다시 켜지면 Shizuku가 연결될 때 다시 끈다
        Gos.watch(this)
        // 잠자기 모드 끄기: 재부팅하면 다시 켜지는 설정이라 부팅마다 한 번 Shizuku가 연결될 때 다시 끈다
        Doze.watch(this)
        // 앱 다크 모드 강제: 재부팅으로 꺼지는 시스템 속성이라 부팅마다 한 번 Shizuku가 연결될 때 다시 켠다
        ForceDark.watch(this)
        // 1.49.0에서 없앤 앱 폭 좁히기·맨 위로 가기가 남긴 설정을 지운다
        RemovedLabCleanup.watch(this)
        // 밝기 고정(실험실 자동 플렉스)이 자동 밝기를 꺼 둔 채 앱이 다시 시작됐으면 되돌린다
        AutoFlex.watchStuckBrightness(this)
        // 예전 업데이트가 듀얼 메신저·보안 폴더에도 깐 GOAT를 Shizuku가 연결되면 지운다(기본 사용자에서만)
        OtherUserCleanup.watch(this)
        // 해상도 낮추기: 확인을 기다리던 중 앱이 다시 시작됐으면 남은 시간으로 이어 가거나 되돌린다
        Resolution.resume(this)
        // 대각선 직접 입력 기능을 없앴다(사용자 요청). 이전 버전 입력값이 남아 있으면 계산에서 빼기 위해 지운다.
        if (SettingsRepository.from(this).clearLegacyDiagonalInput()) {
            LogRepository.from(this).add("이전 버전의 대각선 입력값을 지웠습니다(기능 제거)")
        }
    }
}

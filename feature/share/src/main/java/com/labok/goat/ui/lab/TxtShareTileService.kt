package com.labok.goat.ui.lab

import android.annotation.SuppressLint
import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.labok.goat.data.log.LogRepository

/** 빠른 설정 타일 '클립보드 공유': 누르면 알림창을 닫고 클립보드 내용을 파일로 공유한다([ClipShareActivity]). */
class TxtShareTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        // 진단: 타일을 눌렀는데 아무 반응이 없을 때, 누름이 앱까지 왔는지([ClipShareActivity] 생성 기록과 비교)를 가린다.
        LogRepository.from(applicationContext).add("ClipShare tile: click received (locked=$isLocked)")
        val intent = Intent(this, ClipShareActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            // targetSdk 35부터 PendingIntent를 만든 앱이 직접 허용하지 않으면, 앱이 백그라운드일 때 화면 열기가 막힐 수 있다.
            val options = ActivityOptions.makeBasic()
                .setPendingIntentCreatorBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                .toBundle()
            val pi = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT, options)
            runCatching { startActivityAndCollapse(pi) }
                .onFailure { LogRepository.from(applicationContext).add("ClipShare tile: launch failed: ${it.javaClass.simpleName}: ${it.message}") }
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}

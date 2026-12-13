package com.labok.goat.ui.lab

import com.labok.goat.data.log.LogRepository
import android.content.ClipData
import android.app.Activity
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.labok.goat.core.R
import com.labok.goat.data.lab.MemoShare
import com.labok.goat.ui.text.Copy

/**
 * 클립보드 공유: 클립보드의 글은 TXT로, 이미지·파일은 원본 그대로 곧바로 공유하는 투명 화면. 공유 메뉴가 없는 앱에서 글을 복사만 한 경우에 쓴다.
 * 빠른 설정 타일([TxtShareTileService])이나 GOAT 아이콘을 길게 누른 바로가기에서 연다.
 * 안드로이드는 앞에 떠서 포커스를 받은 앱만 클립보드를 읽게 하므로, 창이 포커스를 받은 뒤 잠깐 기다렸다가 최신 내용을 읽는다.
 * 공유를 마치고 돌아오면 닫는다. 파일은 받는 앱이 아직 읽고 있을 수 있어 바로 지우지 않는다([MemoShare.clear]).
 */
class ClipShareActivity : Activity() {
    private var started = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        started = savedInstanceState?.getBoolean("started") ?: false
        if (!started) LogRepository.from(applicationContext).add("ClipShare: screen opened")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("started", started)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus || started) return
        started = true
        val cm = getSystemService(ClipboardManager::class.java)
        // 포커스를 받은 순간 바로 읽으면 방금 복사한 글이 아니라 그 전 내용이 오는 기기가 있었다(첫 시도에 예전 글이 공유됨).
        // 포커스를 받은 뒤 [SETTLE_MS] 동안 클립보드가 바뀌는지 지켜보고, 그 끝에 다시 읽은 최신 내용을 쓴다.
        val first = cm?.primaryClip
        var latest: ClipData? = first
        var changed = false
        val listener = ClipboardManager.OnPrimaryClipChangedListener {
            changed = true
            cm?.primaryClip?.let { latest = it }
        }
        cm?.addPrimaryClipChangedListener(listener)
        window.decorView.postDelayed({
            cm?.removePrimaryClipChangedListener(listener)
            cm?.primaryClip?.let { latest = it }
            val clip = latest
            val app = applicationContext
            LogRepository.from(app).add("ClipShare: " + describe(first, clip, changed))
            share(clip)
        }, SETTLE_MS)
    }

    private fun share(clip: ClipData?) {
        Thread {
            val files = clip?.let { MemoShare.saveClip(this, it) }.orEmpty()
            runOnUiThread {
                if (files.isEmpty()) {
                    Toast.makeText(this, Copy.text(R.string.lab_clip_empty), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    @Suppress("DEPRECATION")
                    startActivityForResult(MemoShare.chooser(this, files), REQUEST)
                }
            }
        }.start()
    }

    /** 진단용 한 줄: 처음 읽은 것과 최종으로 쓴 것의 길이, 복사된 지 얼마나 됐는지(내용은 남기지 않는다). */
    private fun describe(first: ClipData?, used: ClipData?, changed: Boolean): String {
        fun len(c: ClipData?) = c?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.length ?: -1
        fun age(c: ClipData?) = c?.description?.timestamp?.takeIf { it > 0 }?.let { (System.currentTimeMillis() - it) / 1000 }
        val diff = first !== used && len(first) != len(used)
        return "first ${len(first)} chars -> used ${len(used)} chars" + (age(used)?.let { ", copied ${it}s ago" } ?: "") +
            (if (changed) ", changed while waiting" else "") + (if (diff) ", differs from first read" else "")
    }

    @Deprecated("Activity 결과 API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST) finish()
    }

    private companion object {
        const val REQUEST = 1
        const val SETTLE_MS = 450L
    }
}

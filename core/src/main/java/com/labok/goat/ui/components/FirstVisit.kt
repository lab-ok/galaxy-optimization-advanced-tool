package com.labok.goat.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * 이 화면에 처음 왔는지. 처음 한 번만 큰 소개 그림을 보이고 다음부터는 접어 주 스위치를 위로 올린다
 * (B묶음, 261211: NN/g 온보딩·단계적 공개, Apple HIG 온보딩). 값은 화면에 들어올 때 한 번 정해져 보는 동안 바뀌지 않는다.
 * 다시 보려면 ⋮ → 사용 방법.
 */
@Composable
fun rememberFirstVisit(key: String): Boolean {
    val context = LocalContext.current
    return remember(key) {
        val p = context.getSharedPreferences("first_visit", Context.MODE_PRIVATE)
        val first = !p.getBoolean(key, false)
        if (first) p.edit().putBoolean(key, true).apply()
        first
    }
}

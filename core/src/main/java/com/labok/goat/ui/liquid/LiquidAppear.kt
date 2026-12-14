package com.labok.goat.ui.liquid

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/** 나타남 시작 모습: 투명도와 아래로 내린 거리. */
private const val APPEAR_FROM_ALPHA = 0.6f
private val APPEAR_SHIFT = 8.dp

/** 떠오르기 전에 기다리는 조건: 이어진 두 프레임 간격이 [SMOOTH_GAP_MS] 이하이거나, [SMOOTH_WAIT_MAX_MS]가 지나면 시작한다. */
private const val SMOOTH_GAP_MS = 20L
private const val SMOOTH_WAIT_MAX_MS = 450L

/**
 * 화면·탭이 바뀔 때의 전환(원본 웹 UI의 메뉴 이동 나타남 `lq-appear`·`LiquidNavWait`). AnimatedContent의 내용 바깥 칸에 달고,
 * AnimatedContent에는 `EnterTransition.None togetherWith ExitTransition.KeepUntilTransitionsFinished`를 준다.
 * - 들어오는 내용: 시작 모습(투명도 0.6, 8dp 아래)으로 그려 두고, 첫 구성·배치로 밀린 프레임이 지나 화면이 고르게 흐르면
 *   0.6초 동안 「나타남」 곡선으로 떠오른다. 첫 프레임부터 시작 모습이라 내용이 먼저 보였다가 다시 떠오르지 않는다.
 * - 나가는 내용: 0.3초 동안 흐려지며 사라진다.
 * 투명도와 위치만 graphicsLayer에서 바꿔 움직이는 동안 다시 구성·배치하지 않고, 투명도는 화면 전체를 따로 그리는 레이어 없이
 * 그리기마다 곱한다(ModulateAlpha). 화면 두 장을 반투명 레이어로 겹치면 저사양에서 프레임마다 화면 두 장을 더 그린다.
 * 앱을 처음 열 때(들어오는 중이 아닐 때)나 동작 줄이기가 켜져 있으면 움직이지 않는다.
 */
@Composable
fun Modifier.liquidNav(scope: AnimatedVisibilityScope): Modifier {
    val reduce = LocalReduceMotion.current
    val entering = remember { scope.transition.currentState == EnterExitState.PreEnter } && !reduce
    val out = scope.transition.animateFloat(
        transitionSpec = { tween(if (reduce) 0 else (LiquidMotion.NAV_OUT_MS / UiMotion.speed).toInt(), easing = LiquidMotion.Ease) },
        label = "navOut"
    ) { if (it == EnterExitState.PostExit) 0f else 1f }
    val shift = with(LocalDensity.current) { APPEAR_SHIFT.toPx() }
    val p = remember { Animatable(if (entering) 0f else 1f) }
    if (entering) {
        LaunchedEffect(Unit) {
            awaitSmoothFrames()
            p.animateTo(1f, tween((LiquidMotion.APPEAR_MS / UiMotion.speed).toInt(), easing = LiquidMotion.Appear))
        }
    }
    return graphicsLayer {
        val v = p.value
        // 나타남 곡선은 1을 살짝 넘었다 돌아온다: 위치는 그대로 따라 살짝 솟았다 앉고, 투명도는 1에서 멈춘다
        alpha = (APPEAR_FROM_ALPHA + (1f - APPEAR_FROM_ALPHA) * v.coerceIn(0f, 1f)) * out.value
        translationY = shift * (1f - v)
        compositingStrategy = CompositingStrategy.ModulateAlpha
    }
}

/**
 * 늘 구성해 두는 화면 칸(홈)의 전환: [visible]이 되면 [liquidNav]의 들어오는 내용처럼 떠오르고, 아니게 되면 0.3초 동안 흐려진 뒤
 * 배치하지 않는다(그리지도 누르지도 않고 화면 읽기에도 잡히지 않는다). 구성과 상태(스크롤 위치 등)는 그대로 남는다.
 * 처음부터 보이면 움직이지 않는다.
 */
@Composable
fun Modifier.liquidLayerNav(visible: Boolean): Modifier {
    val reduce = LocalReduceMotion.current
    val shift = with(LocalDensity.current) { APPEAR_SHIFT.toPx() }
    val p = remember { Animatable(if (visible) 1f else 0f) }
    val out = remember { Animatable(if (visible) 1f else 0f) }
    var placed by remember { mutableStateOf(visible) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(visible, reduce) {
        if (first) {
            first = false
            return@LaunchedEffect
        }
        if (visible) {
            placed = true
            out.snapTo(1f)
            if (reduce) {
                p.snapTo(1f)
                return@LaunchedEffect
            }
            p.snapTo(0f)
            awaitSmoothFrames()
            p.animateTo(1f, tween((LiquidMotion.APPEAR_MS / UiMotion.speed).toInt(), easing = LiquidMotion.Appear))
        } else {
            if (!reduce) out.animateTo(0f, tween((LiquidMotion.NAV_OUT_MS / UiMotion.speed).toInt(), easing = LiquidMotion.Ease))
            placed = false
        }
    }
    return this
        .layout { m, c ->
            val pl = m.measure(c)
            layout(pl.width, pl.height) { if (placed) pl.place(0, 0) }
        }
        .graphicsLayer {
            val v = p.value
            alpha = (APPEAR_FROM_ALPHA + (1f - APPEAR_FROM_ALPHA) * v.coerceIn(0f, 1f)) * out.value
            translationY = shift * (1f - v)
            compositingStrategy = CompositingStrategy.ModulateAlpha
        }
}

/** 프레임이 고르게 흐를 때까지 기다린다(이어진 두 간격이 [SMOOTH_GAP_MS] 이하, 늦어도 [SMOOTH_WAIT_MAX_MS]). */
private suspend fun awaitSmoothFrames() {
    val start = withFrameNanos { it }
    var last = start
    var smooth = 0
    while (true) {
        val now = withFrameNanos { it }
        smooth = if ((now - last) / 1_000_000L <= SMOOTH_GAP_MS) smooth + 1 else 0
        last = now
        if (smooth >= 2 || (now - start) / 1_000_000L >= SMOOTH_WAIT_MAX_MS) return
    }
}

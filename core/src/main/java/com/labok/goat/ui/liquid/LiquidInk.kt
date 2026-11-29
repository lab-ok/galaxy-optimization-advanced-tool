package com.labok.goat.ui.liquid

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import kotlin.math.hypot
import kotlin.math.max
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 누른 자리 잉크(원본 웹 UI LiquidUI.inkReveal + holdPress).
 * - 누른 자리에서 옅은 잉크 원이 0.48초 부드러운 감속으로 번진다.
 * - 손을 빨리 떼도 누른 모습을 최소 0.14초 두고, 0.2초에 걸쳐 걷힌다(누른 표시가 안 보이는 일 없음).
 * - 움직임 줄이기면 번짐 없이 바로 채웠다가 걷는다.
 * Material 물결(ripple) 대신 앱 전체 기본 표시로 쓴다([LiquidTheme]이 LocalIndication으로 건넨다).
 */
class LiquidInk(private val color: Color, private val reduce: Boolean) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = InkNode(interactionSource, color, reduce)
    override fun equals(other: Any?) = other is LiquidInk && other.color == color && other.reduce == reduce
    override fun hashCode() = color.hashCode() * 31 + reduce.hashCode()
}

private class InkNode(
    private val source: InteractionSource,
    private val color: Color,
    private val reduce: Boolean
) : Modifier.Node(), DrawModifierNode {
    private val grow = Animatable(0f)
    private val alpha = Animatable(0f)
    private var origin = Offset.Unspecified
    private var pressedAt = 0L
    private var job: Job? = null

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { i ->
                when (i) {
                    is PressInteraction.Press -> press(i.pressPosition)
                    is PressInteraction.Release, is PressInteraction.Cancel -> release()
                }
            }
        }
    }

    private fun press(at: Offset) {
        job?.cancel()
        origin = at
        pressedAt = System.currentTimeMillis()
        job = coroutineScope.launch {
            alpha.snapTo(1f)
            grow.snapTo(0f)
            if (reduce) grow.snapTo(1f) else grow.animateTo(1f, tween(LiquidMotion.INK_MS, easing = LiquidMotion.Soft)) { invalidateDraw() }
            invalidateDraw()
        }
    }

    private fun release() {
        val growing = job
        job = coroutineScope.launch {
            val held = System.currentTimeMillis() - pressedAt
            if (held < LiquidMotion.HOLD_MIN_MS) delay(LiquidMotion.HOLD_MIN_MS - held)
            // 번짐이 끝나기 전에 떼면 끝까지 번진 뒤 걷는다(잉크가 중간에 잘려 사라지지 않게)
            growing?.join()
            if (reduce) alpha.snapTo(0f) else alpha.animateTo(0f, tween(LiquidMotion.FADE_OUT_MS, easing = LiquidMotion.Ease)) { invalidateDraw() }
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val a = alpha.value
        if (a <= 0f) return
        val o = if (origin == Offset.Unspecified) center else origin
        // 누른 자리에서 가장 먼 모서리까지 덮는 반지름
        val far = max(max(hypot(o.x, o.y), hypot(size.width - o.x, o.y)), max(hypot(o.x, size.height - o.y), hypot(size.width - o.x, size.height - o.y)))
        drawCircle(color.copy(alpha = INK_ALPHA * a), radius = far * grow.value, center = o)
    }

    private companion object {
        /** 잉크 진하기(원본 웹 UI .lq-ink 옅은 잉크) */
        const val INK_ALPHA = 0.10f
    }
}

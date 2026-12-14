package com.labok.goat.ui.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.labok.goat.ui.liquid.GalaxyFont
import com.labok.goat.ui.liquid.LiquidColors
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.LocalReduceMotion

/*
 * 사용 방법·안내 그림의 공통 도구: 반복 진행값, 그림판, 글자, 값 알약.
 * 동작 줄이기가 켜져 있으면 진행값은 1(끝 장면)로 멈춘다.
 */

/**
 * 설명 그림이 화면에 들어온 뒤 움직이는 시간. 이 시간(반복 단위로 올림, 최소 두 번)이 지나면 [artLoop]가 쉬는 장면에서 멈춘다.
 * 그림이 끝없이 돌면 가만히 보고 있어도 매 프레임 다시 그려 저사양 폰에서 스크롤·누름이 버벅이고 배터리를 쓴다
 * (1.61.3 실측: 주사율·GOS·절전 화면이 쉬는 동안 에뮬레이터 15Hz의 모든 프레임을 그림). 늘 보이는 장식은 들어온 뒤 6초만 움직인다.
 */
const val ART_PLAY_MS = 6_000

/**
 * 0→1을 [periodMs]마다 반복하는 진행값. [ART_PLAY_MS] 동안 반복한 뒤 [rest](동작 줄이기와 같은 쉬는 장면)에 멈춘다.
 * [reverse]면 0→1→0으로 오가고 마지막에 [rest]로 간다. 그림이 화면에서 빠졌다가 다시 들어오면(새로 구성되면) 처음부터 다시 돈다.
 */
@Composable
fun artLoop(periodMs: Int, reverse: Boolean = false, rest: Float = 1f, delayMs: Int = 0, easing: Easing? = null): Float {
    val reduce = LocalReduceMotion.current
    val a = remember { Animatable(if (reduce) rest else 0f) }
    LaunchedEffect(periodMs, reverse, reduce) {
        if (reduce) {
            a.snapTo(rest)
            return@LaunchedEffect
        }
        val ease = easing ?: if (reverse) FastOutSlowInEasing else LinearEasing
        val legs = maxOf(2, (ART_PLAY_MS + periodMs - 1) / periodMs)
        if (reverse) {
            // 마지막 다리가 0에서 [rest]로 가도록 앞 다리 수를 짝수로 맞춘다
            var target = 1f
            repeat(if (legs % 2 == 0) legs else legs - 1) {
                a.animateTo(target, tween(periodMs, delayMs, ease))
                target = 1f - target
            }
            a.animateTo(rest, tween((periodMs * rest).toInt().coerceAtLeast(1), delayMs, ease))
        } else {
            repeat(legs - 1) {
                a.snapTo(0f)
                a.animateTo(1f, tween(periodMs, delayMs, ease))
            }
            a.snapTo(0f)
            a.animateTo(rest, tween((periodMs * rest).toInt().coerceAtLeast(1), delayMs, ease))
        }
    }
    return a.value
}

/**
 * 0→1을 [periodMs]마다 반복하는 진행값(실제 시간). [artLoop]과 달리 시스템 애니메이션 배율(개발자 옵션·애니메이션 속도)을
 * 따르지 않는다. 애니메이션 속도 그림처럼 그 배율 자체를 보여 주는 그림에 쓴다(배율이 두 번 걸리지 않게).
 * [forever]가 아니면 [ART_PLAY_MS](반복 단위로 올림, 최소 두 번) 뒤 [rest]에서 멈춘다. 로딩 표시처럼 기다리는 동안 계속 돌아야 하면 [forever].
 */
@Composable
fun realTimeLoop(periodMs: Int, forever: Boolean = false, rest: Float = 1f): Float {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(periodMs, forever) {
        val playMs = maxOf(2, (ART_PLAY_MS + periodMs - 1) / periodMs).toLong() * periodMs - ((1f - rest) * periodMs).toLong()
        val start = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val ms = (now - start) / 1_000_000L
            if (!forever && ms >= playMs) {
                t = rest
                break
            }
            t = (ms % periodMs).toFloat() / periodMs
        }
    }
    return t
}

@Composable
fun ArtCanvas(height: Dp = 150.dp, draw: DrawScope.(LiquidColors, TextMeasurer) -> Unit) {
    val c = LocalLiquid.current
    val tm = rememberTextMeasurer()
    Canvas(Modifier.fillMaxWidth().height(height)) { draw(c, tm) }
}

/** 가운데 정렬 글자. */
fun DrawScope.artLabel(tm: TextMeasurer, text: String, center: Offset, color: Color, sizeSp: Int = 11, bold: Boolean = false) {
    val l = tm.measure(text, TextStyle(fontFamily = GalaxyFont, color = color, fontSize = (sizeSp / fontScale).sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium))
    drawText(l, topLeft = Offset(center.x - l.size.width / 2f, center.y - l.size.height / 2f))
}

/** 값 표시 알약. */
fun DrawScope.artPill(tm: TextMeasurer, c: LiquidColors, text: String, center: Offset, filled: Boolean) {
    val l = tm.measure(text, TextStyle(fontFamily = GalaxyFont, color = if (filled) c.onInk else c.muted, fontSize = (10f / fontScale).sp, fontWeight = FontWeight.Bold))
    val w = l.size.width + 14.dp.toPx()
    val h = l.size.height + 6.dp.toPx()
    drawRoundRect(if (filled) c.ink else c.line, Offset(center.x - w / 2, center.y - h / 2), Size(w, h), CornerRadius(h / 2))
    drawText(l, topLeft = Offset(center.x - l.size.width / 2f, center.y - l.size.height / 2f))
}

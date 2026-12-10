package com.labok.goat.ui.liquid

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * 둥근 사각 초타원 모서리(원본 웹 UI liquid_ui corner-shape: superellipse 와 같은 인상).
 * 모서리 곡선을 반경의 [EXTENT]배 길이로 늘려 직선에서 곡선으로 매끄럽게 넘어가게 한다.
 * 반경이 짧은 변의 절반 이상이면(알약·원) [CapsuleShape]로 그린다.
 */
class SmoothShape(private val radius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { radius.toPx() }
        val half = minOf(size.width, size.height) / 2f
        if (r <= 0f) return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
        if (r >= half) return CapsuleShape.createOutline(size, layoutDirection, density)
        val p = minOf(r * EXTENT, half)
        val k = p * HANDLE
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(p, 0f)
            lineTo(w - p, 0f)
            cubicTo(w - p + k, 0f, w, p - k, w, p)
            lineTo(w, h - p)
            cubicTo(w, h - p + k, w - p + k, h, w - p, h)
            lineTo(p, h)
            cubicTo(p - k, h, 0f, h - p + k, 0f, h - p)
            lineTo(0f, p)
            cubicTo(0f, p - k, p - k, 0f, p, 0f)
            close()
        }
        return Outline.Generic(path)
    }

    override fun equals(other: Any?) = other is SmoothShape && other.radius == radius
    override fun hashCode() = radius.hashCode()

    private companion object {
        /** 곡선이 차지하는 길이 = 반경 × 1.5(원형 모서리보다 길게 시작해 부드럽게 꺾인다). */
        const val EXTENT = 1.5f
        /** 손잡이 길이 비율. 원형 근사는 0.552, 값을 키울수록 모서리가 더 각진 초타원이 된다. */
        const val HANDLE = 0.64f
    }
}

/**
 * 부드러운 알약(원본 웹 UI liquid_ui 2.35 capsulePath). 곧은 변과 둥근 끝을 반원으로 바로 붙이지 않고,
 * 곡률이 0에서 서서히 커지는 클로소이드로 이어 양 끝 곡률이 끊기지 않게 한다(이음 한쪽이 도는 각 [DEG]).
 * 가로 알약이고 높이가 24dp 이상일 때만 이 모양이다. 세로 알약·원·작은 알약은 반원 끝(차이가 안 보인다).
 */
object CapsuleShape : Shape {
    private const val DEG = 20f
    private const val MIN_H_DP = 24f
    private val unit20 = unit(DEG)
    private val unit0 = unit(0f)

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, w, h))
        if (h > w || h < MIN_H_DP * density.density) return RoundedCornerShape(50).createOutline(size, layoutDirection, density)
        var u = unit20
        if (2 * u.depth * h > w) u = unit0 // 짧으면 반원(이음 둘 자리가 없다)
        val d = u.depth * h
        val path = Path().apply {
            moveTo(d, 0f)
            for (i in u.xs.indices) lineTo(w - d + u.xs[i] * h, u.ys[i] * h)
            for (i in u.xs.indices) lineTo(d - u.xs[i] * h, h - u.ys[i] * h)
            close()
        }
        return Outline.Generic(path)
    }

    /** 높이 1 기준 오른쪽 끝 곡선 점(위 → 아래)과 끝이 곧은 변보다 튀어나온 깊이. 각마다 한 번만 계산한다. */
    private class Unit(val xs: FloatArray, val ys: FloatArray, val depth: Float)

    private fun unit(deg: Float): Unit {
        val th = deg.coerceIn(0f, 80f) * Math.PI / 180
        val n = 240
        val l1 = 2 * th
        val la = Math.PI - 2 * th
        val len = 2 * l1 + la
        val ds = len / n
        var x = 0.0
        var y = 0.0
        var a = 0.0
        val rx = ArrayList<Double>()
        val ry = ArrayList<Double>()
        rx += 0.0; ry += 0.0
        for (i in 0 until n) {
            val t = (i + 0.5) * ds
            val k = when {
                t < l1 -> t / l1
                t < l1 + la -> 1.0
                else -> (len - t) / l1
            }
            a += k * ds / 2
            x += Math.cos(a) * ds
            y += Math.sin(a) * ds
            a += k * ds / 2
            if (i % 5 == 4) { rx += x; ry += y }
        }
        val sc = 1 / y
        val xs = FloatArray(rx.size) { (rx[it] * sc).toFloat() }
        val ys = FloatArray(ry.size) { (ry[it] * sc).toFloat() }
        return Unit(xs, ys, xs.max())
    }
}

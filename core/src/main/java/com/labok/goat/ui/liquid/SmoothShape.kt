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
 * 반경이 짧은 변의 절반 이상이면(알약·원) 원본 웹 UI처럼 원형(round) 모서리로 그린다.
 */
class SmoothShape(private val radius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { radius.toPx() }
        val half = minOf(size.width, size.height) / 2f
        if (r <= 0f) return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
        if (r >= half) return RoundedCornerShape(50).createOutline(size, layoutDirection, density)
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

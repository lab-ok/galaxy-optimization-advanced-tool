package com.labok.goat.ui.liquid

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.labok.goat.ui.liquid.Text

/**
 * 액체 칩 선택: 고른 칩 아래의 방울이 연체 물리([SoftBlob])로 옮겨 간다. 이동 방향 앞쪽이 먼저 끌려가 길쭉해졌다가
 * 표면장력과 압력으로 둥글게 돌아오며 한 번 출렁인다. 칩 글자는 방울이 덮은 만큼 배경색으로 반전된다.
 * [content]를 주면 글자 대신 그 내용(예: 아이콘 그림)을 칸에 그리고 [label]은 화면 읽기용 이름으로만 쓴다. 칸 높이는 [height].
 */
@Composable
fun <T> LiquidChips(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = LiquidShape.control,
    content: (@Composable (option: T, cover: Float) -> Unit)? = null
) {
    val haptics = rememberLiquidHaptics()
    val c = LocalLiquid.current
    val reduce = LocalReduceMotion.current
    val lefts = remember(options) { mutableStateListOf<Float>().apply { repeat(options.size) { add(0f) } } }
    val widths = remember(options) { mutableStateListOf<Float>().apply { repeat(options.size) { add(0f) } } }
    val span = remember { FloatArray(2) }
    // 고른 값이 목록에 없으면(예: 직접 맞춘 값) 방울을 그리지 않는다
    val none = selected !in options
    val index = options.indexOf(selected).coerceAtLeast(0)
    val blob = rememberSoftBlob()
    var trackH by remember { mutableFloatStateOf(0f) }
    // 칸 위치·폭이 바뀌어도(폴드를 펴거나 화면 폭이 달라질 때) 다시 맞춘다. 고른 칸이 바뀐 때만 출렁이며 옮기고,
    // 크기만 바뀐 때는 그 자리에 바로 놓는다(예전 폭으로 남아 옆 칸까지 덮는 일을 막는다).
    val left = lefts.getOrNull(index) ?: 0f
    val width = widths.getOrNull(index) ?: 0f
    var placedIndex by remember { mutableIntStateOf(-1) }
    LaunchedEffect(index, left, width, trackH) {
        if (width <= 0f || trackH <= 0f) return@LaunchedEffect
        val move = placedIndex != -1 && placedIndex != index
        blob.moveTo(left + width / 2, trackH / 2, width, trackH, animate = move && !reduce)
        placedIndex = index
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .semantics { role = Role.RadioButton }
    ) {
        // 트랙 테두리는 맨 아래 층에 그린다. Modifier.border는 내용 위에 그려져 고른 칩(검은 방울)의 가장자리를 가린다.
        // 테두리도 공용 알약과 같은 부드러운 알약 곡선(원본 웹 UI 2.35)으로 그린다.
        val edge = remember { Path() }
        Canvas(Modifier.matchParentSize()) {
            val stroke = 1.dp.toPx()
            edge.reset()
            edge.addOutline(CapsuleShape.createOutline(Size(size.width - stroke, size.height - stroke), layoutDirection, this))
            translate(stroke / 2, stroke / 2) { drawPath(edge, c.line, style = Stroke(stroke)) }
        }
        val path = remember { Path() }
        Canvas(Modifier.matchParentSize().onSizeChanged { trackH = it.height.toFloat() }) {
            blob.frame // 프레임마다 다시 그리기
            if (blob.blob.ready && !none) drawPath(blob.blob.path(path), c.ink)
        }
        Row(Modifier.matchParentSize()) {
            options.forEachIndexed { i, option ->
                val isSel = i == index
                // 방울이 이 칩을 덮은 정도(0~1)만큼 글자를 배경색으로 바꾼다.
                blob.frame
                val cover = if (none) {
                    0f
                } else if (!blob.blob.ready || widths[i] <= 0f) {
                    (if (isSel) 1f else 0f)
                } else {
                    // 방울 가로 범위가 칩 가운데 절반(글자 자리)을 덮은 비율. 중심 거리로 재면 방울 가장자리가
                    // 이미 글자를 덮었는데도 글자가 잉크색으로 남아 방울과 같은 색이 되어 사라져 보였다
                    blob.blob.spanX(span)
                    val l = lefts[i] + widths[i] / 4
                    val r = lefts[i] + widths[i] * 3 / 4
                    ((minOf(span[1], r) - maxOf(span[0], l)) / (r - l)).coerceIn(0f, 1f)
                }
                val textColor = lerp(c.ink, c.onInk, cover)
                val interaction = remember { MutableInteractionSource() }
                Box(
                    Modifier
                        .weight(1f)
                        .height(height)
                        .onGloballyPositioned {
                            lefts[i] = it.positionInParent().x
                            widths[i] = it.size.width.toFloat()
                        }
                        .liquidPress(interaction, releaseHaptic = false)
                        .clickable(interaction, indication = null) {
                            if (option != selected) haptics.segment()
                            onSelect(option)
                        }
                        .semantics {
                            this.selected = isSel
                            if (content != null) contentDescription = label(option)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (content != null) {
                        content(option, cover)
                        return@Box
                    }
                    FitLabel(label(option), textColor, if (isSel) FontWeight.SemiBold else FontWeight.Medium)
                }
            }
        }
    }
}

/**
 * 칩 글자: 칸보다 길면 한 줄을 지키며 글자만 줄인다(최대 60%까지). 좁은 화면에 글자를 크게 하면 칩이 여러 개일 때
 * 글자가 칸 폭에 눌려 한 글자씩 세로로 서고 위아래가 잘렸다.
 */
@Composable
private fun FitLabel(text: String, color: androidx.compose.ui.graphics.Color, weight: FontWeight) {
    val measurer = rememberTextMeasurer()
    val style = LocalTextStyle.current.copy(fontWeight = weight)
    BoxWithConstraints(Modifier.padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
        val maxPx = constraints.maxWidth
        val natural = remember(text, style, maxPx) { measurer.measure(text, style, softWrap = false, maxLines = 1).size.width }
        val k = if (natural > maxPx && natural > 0) (maxPx.toFloat() / natural).coerceAtLeast(0.6f) else 1f
        Text(text, color = color, style = style.copy(fontSize = style.fontSize * k), maxLines = 1, softWrap = false)
    }
}

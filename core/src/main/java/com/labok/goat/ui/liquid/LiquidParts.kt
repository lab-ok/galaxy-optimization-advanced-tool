package com.labok.goat.ui.liquid

import com.labok.goat.ui.components.CardTitle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.labok.goat.ui.components.Gap

/*
 * 원본 웹 UI liquid_ui 표준 부품을 GOAT로 옮긴 것(261129 UX 레퍼런스화).
 * 모서리는 동심 규칙: 알약(짧은 변 절반)은 반원, 둥근 사각은 초타원(SmoothShape).
 */

/** 안내 상자 종류(원본 웹 UI notice variant). */
enum class NoticeKind { Info, Warn, Danger }

/**
 * 안내 상자(원본 웹 UI notice): 판 안에서 알아야 할 상황을 아이콘과 함께 진한 단색 상자 한 줄로 알린다.
 * 모서리 반경 = min(높이/2, 22dp) — 한두 줄은 알약, 긴 문장은 둥근 사각. 원 아이콘은 왼쪽 위 모서리와 동심.
 */
@Composable
fun LiquidNotice(text: String, modifier: Modifier = Modifier, kind: NoticeKind = NoticeKind.Warn) {
    val c = LocalLiquid.current
    val fill = if (kind == NoticeKind.Danger) c.danger else c.ink
    val icon = if (kind == NoticeKind.Info) Icons.Outlined.Info else Icons.Outlined.Warning
    Row(
        modifier.fillMaxWidth().background(fill, SmoothShape(NOTICE_RADIUS)).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(24.dp).background(c.onInk.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = c.onInk, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(text, color = c.onInk, style = MaterialTheme.typography.bodySmall)
    }
}

/** 안내 상자 모서리 상한(카드 반경과 같음). 낮으면 SmoothShape가 알약으로 그린다. */
private val NOTICE_RADIUS = LiquidShape.card

/** 상태 알약 종류(원본 웹 UI status_pill variant). */
enum class PillKind { Ok, Idle, Warn, Danger }

/**
 * 상태 알약(원본 웹 UI status_pill): 점과 짧은 글로 상태(켜짐·대기·연결 필요)를 알린다. 모양은 늘 알약(반원).
 * [dot]이 false면 점 없이 글만.
 */
@Composable
fun LiquidStatusPill(text: String, modifier: Modifier = Modifier, kind: PillKind = PillKind.Idle, dot: Boolean = true) {
    val c = LocalLiquid.current
    val tone: Color = when (kind) {
        PillKind.Ok -> c.ink
        PillKind.Idle -> c.muted
        PillKind.Warn -> c.ink
        PillKind.Danger -> c.danger
    }
    val filled = kind == PillKind.Ok
    Row(
        modifier
            .background(if (filled) tone else tone.copy(alpha = 0.10f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val fg = if (filled) c.onInk else tone
        if (dot) {
            Box(Modifier.size(6.dp).background(fg, CircleShape))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = fg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * 빈 상태 안내(원본 웹 UI empty_state): 보일 것이 없을 때 가운데 큰 원 아이콘 아래 문제(제목)·원인 한 줄·해결 단추를 차례로.
 * 원 아이콘은 혼자 떠 있는 장식이라 초타원이 아니라 원형.
 */
@Composable
fun LiquidEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    cause: String? = null,
    actions: @Composable (RowScope.() -> Unit)? = null
) {
    val c = LocalLiquid.current
    Column(modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (icon != null) {
            Box(Modifier.size(56.dp).background(c.ink.copy(alpha = 0.08f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = c.muted, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(Gap.Item))
        }
        Text(title, color = c.ink, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        if (cause != null) Text(cause, color = c.muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        if (actions != null) {
            Spacer(Modifier.height(Gap.Item))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = actions)
        }
    }
}

/**
 * 도움말(원본 웹 UI help_tip): 원형 ? 단추. 누르면 설명 판이 팝업·말풍선이 아니라 흐름 안에서 열리고, 다시 누르면 닫힌다.
 * 설명([help])은 단추 줄 아래 판에 들어간다. 단추는 [label] 줄 오른쪽 끝.
 */
@Composable
fun LiquidHelpTip(label: String, help: String, modifier: Modifier = Modifier, helpLabel: String = "?") {
    val c = LocalLiquid.current
    var open by rememberSaveable { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = c.ink, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (open) c.ink else c.ink.copy(alpha = 0.10f))
                    .clickable(role = Role.Button) { open = !open }
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center
            ) {
                Text(helpLabel, color = if (open) c.onInk else c.ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            }
        }
        LiquidExpand(open) {
            Text(
                help,
                color = c.muted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp).fillMaxWidth().background(c.ink.copy(alpha = 0.06f), SmoothShape(INNER_RADIUS)).padding(12.dp)
            )
        }
    }
}

/** 카드(22) − 카드 여백(16) = 카드 안 상자 반경(동심). */
private val INNER_RADIUS = 6.dp

/**
 * 접이식 줄(원본 웹 UI accordion): 제목 줄을 누르면 본문 판이 펼쳐지고(0.3초 부드러운 감속), 다시 누르면 접힌다(0.5초).
 * 화살표는 펼치면 위로 돈다.
 */
@Composable
fun LiquidAccordion(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    initiallyOpen: Boolean = false,
    content: @Composable () -> Unit
) {
    var open by rememberSaveable { mutableStateOf(initiallyOpen) }
    LiquidAccordion(title, open, { open = !open }, modifier, subtitle, content)
}

/** 접이식 줄 — 열림 상태를 화면이 쥐는 판(다른 곳에서도 열림을 쓰거나 바꿀 때). */
@Composable
fun LiquidAccordion(
    title: String,
    open: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    val c = LocalLiquid.current
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clip(SmoothShape(INNER_RADIUS)).clickable(role = Role.Button, onClick = onToggle).padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                CardTitle(title)
                if (subtitle != null) Text(subtitle, color = c.muted, style = MaterialTheme.typography.bodySmall)
            }
            ExpandChevron(open)
        }
        LiquidExpand(open, content)
    }
}

/** 펼침·접힘 표준 움직임(motion.md: 펼침 0.3초·접힘 0.5초 부드러운 감속, 내용 나타남 0.25초·감춤 0.2초). */
@Composable
fun LiquidExpand(visible: Boolean, content: @Composable () -> Unit) {
    val reduce = LocalReduceMotion.current
    AnimatedVisibility(
        visible,
        enter = if (reduce) fadeIn(tween(0)) else expandVertically(tween(LiquidMotion.EXPAND_MS, easing = LiquidMotion.Soft), expandFrom = Alignment.Top) + fadeIn(tween(LiquidMotion.FADE_IN_MS, easing = LiquidMotion.Ease)),
        exit = if (reduce) fadeOut(tween(0)) else shrinkVertically(tween(LiquidMotion.COLLAPSE_MS, easing = LiquidMotion.Soft)) + fadeOut(tween(LiquidMotion.FADE_OUT_MS, easing = LiquidMotion.Ease))
    ) { content() }
}

/** 접기 화살표: 펼치면 위로 돈다(펼침과 같은 0.3초 부드러운 감속). 카드 전체가 머리인 접기도 이 화살표를 쓴다. */
@Composable
fun ExpandChevron(open: Boolean, modifier: Modifier = Modifier) {
    val c = LocalLiquid.current
    val reduce = LocalReduceMotion.current
    val turn by animateFloatAsState(if (open) 180f else 0f, if (reduce) tween(0) else tween(LiquidMotion.EXPAND_MS, easing = LiquidMotion.Soft), label = "chevron")
    Icon(Icons.Outlined.KeyboardArrowDown, null, tint = c.ink, modifier = modifier.rotate(turn))
}

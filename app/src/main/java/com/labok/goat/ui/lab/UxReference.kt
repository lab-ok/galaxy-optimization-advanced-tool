package com.labok.goat.ui.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.labok.goat.ui.components.DangerConfirmBox
import com.labok.goat.ui.components.Gap
import com.labok.goat.ui.components.InfoRow
import com.labok.goat.ui.components.Space
import com.labok.goat.ui.liquid.GlassCard
import com.labok.goat.ui.liquid.LiquidAccordion
import com.labok.goat.ui.liquid.LiquidButton
import com.labok.goat.ui.liquid.LiquidChips
import com.labok.goat.ui.liquid.LiquidEmptyState
import com.labok.goat.ui.liquid.LiquidHelpTip
import com.labok.goat.ui.liquid.LiquidLoader
import com.labok.goat.ui.liquid.LiquidNotice
import com.labok.goat.ui.liquid.LiquidProgressButton
import com.labok.goat.ui.liquid.LiquidRadioGroup
import com.labok.goat.ui.liquid.LiquidRadioRow
import com.labok.goat.ui.liquid.LiquidSlider
import com.labok.goat.ui.liquid.LiquidStatusPill
import com.labok.goat.ui.liquid.LiquidSwitchRow
import com.labok.goat.ui.liquid.LiquidTextField
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.NoticeKind
import com.labok.goat.ui.liquid.PillKind
import com.labok.goat.ui.liquid.Text

/**
 * UX 레퍼런스(실험실, 261129 소장 「UX 레퍼런스화」): 트래픽스 UX 레퍼런스 페이지처럼 GOAT 리퀴드 표준 부품을 한곳에 모은다.
 * 새 화면은 여기 있는 부품만 쓴다. 부품을 더하면 이 화면에도 견본을 더한다.
 * 실험실 화면이라 문구는 문자열 자원 대신 바로 쓴다(다른 실험실 카드와 같음).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UxReference() {
    val c = LocalLiquid.current
    Column(verticalArrangement = Arrangement.spacedBy(Gap.Card)) {
        GlassCard {
            Text("UX 레퍼런스", fontWeight = FontWeight.SemiBold, color = c.ink)
            Text("리퀴드 표준 부품 모음입니다. 새 화면은 여기 있는 부품으로만 만듭니다. 모서리: 카드 22 · 안쪽 6(동심) · 알약은 반원, 둥근 사각은 초타원.", color = c.muted, style = MaterialTheme.typography.bodySmall)
        }
        Ref("단추") {
            LiquidButton("주 단추", onClick = {}, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(Gap.Item))
            LiquidButton("보조 단추", onClick = {}, primary = false, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(Gap.Item))
            LiquidButton("위험 단추", onClick = {}, danger = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(Gap.Item))
            LiquidButton("꺼진 단추(누르면 까닭)", onClick = {}, enabled = false, disabledHint = "Shizuku를 연결하면 쓸 수 있습니다.", modifier = Modifier.fillMaxWidth())
            var p by remember { mutableStateOf<Float?>(null) }
            Spacer(Modifier.height(Gap.Item))
            LiquidProgressButton("진행 단추", progress = p, status = "진행 중", onClick = { p = if (p == null) 0.6f else null }, modifier = Modifier.fillMaxWidth())
        }
        Ref("선택") {
            var chip by remember { mutableIntStateOf(0) }
            LiquidChips(listOf(0, 1, 2), chip, { listOf("전체", "활성화", "비활성화")[it] }, { chip = it }, Modifier.fillMaxWidth())
            var on by remember { mutableStateOf(true) }
            Spacer(Modifier.height(Gap.Item))
            LiquidSwitchRow("스위치 줄", "설명 한 줄", on, true) { on = it }
            var r by remember { mutableIntStateOf(0) }
            LiquidRadioGroup {
                LiquidRadioRow("라디오 하나", "설명", r == 0, true) { r = 0 }
                LiquidRadioRow("라디오 둘", null, r == 1, true) { r = 1 }
            }
            var v by remember { mutableIntStateOf(60) }
            Spacer(Modifier.height(Gap.Item))
            LiquidSlider(v, 0..100, { v = it }, {}, { "$it%" }, "조절바 설명")
        }
        Ref("입력") {
            var t by remember { mutableStateOf("") }
            LiquidTextField(t, { t = it }, "검색어", leading = { androidx.compose.material3.Icon(Icons.Outlined.Search, null, tint = c.muted) })
        }
        Ref("안내 상자") {
            LiquidNotice("정보: 재부팅 후에도 설정이 유지됩니다.", kind = NoticeKind.Info)
            Spacer(Modifier.height(Gap.Item))
            LiquidNotice("경고: Shizuku 연결이 끊어져 이 기능이 멈췄습니다. 다시 연결하면 이어서 동작합니다.", kind = NoticeKind.Warn)
            Spacer(Modifier.height(Gap.Item))
            LiquidNotice("위험: 되돌릴 수 없습니다.", kind = NoticeKind.Danger)
        }
        Ref("상태 알약") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.Inline), verticalArrangement = Arrangement.spacedBy(Space.Inline)) {
                LiquidStatusPill("켜짐", kind = PillKind.Ok)
                LiquidStatusPill("꺼짐", kind = PillKind.Idle)
                LiquidStatusPill("Shizuku 필요", kind = PillKind.Warn)
                LiquidStatusPill("오류", kind = PillKind.Danger)
                LiquidStatusPill("점 없음", dot = false)
            }
        }
        Ref("도움말·접기") {
            LiquidHelpTip("도움말 줄", "? 단추를 누르면 설명 판이 팝업이 아니라 흐름 안에서 열립니다. 다시 누르면 닫힙니다.")
            Spacer(Modifier.height(Gap.Item))
            LiquidAccordion("접이식 줄", subtitle = "누르면 펼쳐집니다") {
                Text("펼친 내용입니다. 펼침 0.3초, 접힘 0.5초 부드러운 감속.", color = c.muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        Ref("빈 상태") {
            LiquidEmptyState("바꾼 앱이 없습니다", icon = Icons.Outlined.Search, cause = "앱별 배율을 바꾸면 여기에 보입니다.") {
                LiquidButton("앱 고르기", onClick = {})
            }
        }
        Ref("위험 확인") {
            DangerConfirmBox("모든 설정을 처음대로 돌립니다", "되돌릴 수 없습니다.") {
                LiquidButton("취소", onClick = {}, primary = false, modifier = Modifier.weight(1f))
                LiquidButton("돌리기", onClick = {}, danger = true, modifier = Modifier.weight(1f))
            }
        }
        Ref("정보 줄·로딩") {
            InfoRow("버전", "1.58.4")
            Spacer(Modifier.height(Gap.Item))
            InfoRow("라이선스", "GPL-3.0", emphasize = true)
            Spacer(Modifier.height(Gap.Item))
            LiquidLoader("불러오는 중")
        }
    }
}

/** 견본 한 묶음: 카드 제목 아래 부품을 세로로. */
@Composable
private fun Ref(title: String, content: @Composable () -> Unit) {
    val c = LocalLiquid.current
    GlassCard {
        Text(title, fontWeight = FontWeight.SemiBold, color = c.ink)
        Spacer(Modifier.height(Gap.Item))
        content()
    }
}


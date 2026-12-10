package com.labok.goat.ui.liquid

import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.remember
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.labok.goat.ui.components.Space
import com.labok.goat.ui.liquid.Text

/**
 * 제목·설명과 오른쪽 [LiquidSwitch] 한 줄. 화면 읽기가 제목·설명·켜짐 상태를 한 항목으로 읽도록 줄 전체를 묶는다.
 */
@Composable
fun LiquidSwitchRow(
    title: String,
    desc: String?,
    checked: Boolean,
    enabled: Boolean,
    /** 화면 읽기가 스위치를 읽을 이름. 보통 제목과 같다. */
    label: String = title,
    onChange: (Boolean) -> Unit
) {
    val c = LocalLiquid.current
    val haptics = rememberLiquidHaptics()
    val interaction = remember { MutableInteractionSource() }
    // 줄 전체가 스위치다: 글자를 눌러도 켜지고 누를 수 있는 면적이 넓다. TalkBack은 「제목, 설명, 켜짐/꺼짐, 스위치」로 한 번에 읽는다
    // (예전에는 스위치만 눌렸고 제목·설명과 스위치를 따로 읽었다, 261211 접근성 점검·Android 접근성 기본값)
    Row(
        Modifier
            .toggleable(checked, interaction, null, enabled, Role.Switch) { on ->
                haptics.toggle(on)
                onChange(on)
            }
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            // 쓸 수 없는 줄은 제목도 흐리게 한다(스위치만 흐려져 쓸 수 있는 것처럼 보였다, 조합 점검)
            Text(title, fontWeight = FontWeight.SemiBold, color = if (enabled) c.ink else c.muted)
            desc?.let { Text(it, color = c.muted, style = MaterialTheme.typography.bodySmall) }
        }
        Spacer(Modifier.width(Space.IconText))
        LiquidSwitch(checked, onChange, enabled = enabled, label = label, rowInteraction = interaction)
    }
}

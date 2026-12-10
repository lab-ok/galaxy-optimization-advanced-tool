package com.labok.goat.a11y

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.labok.goat.ui.components.CardTitle
import com.labok.goat.ui.components.NeedShizukuCard
import com.labok.goat.ui.liquid.LiquidButton
import com.labok.goat.ui.liquid.LiquidSwitchRow
import com.labok.goat.ui.liquid.LiquidTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * 공용 부품의 접근성 규칙(261211 접근성 점검, ATF가 쓰는 Compose 1.8 전까지의 대신 검사):
 * 누를 수 있는 곳은 48dp 이상·이름이 있고, 스위치 줄은 줄 전체가 스위치 하나이며, 카드 제목은 「제목」이다.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AccessibilityRulesTest {
    @get:Rule val compose = createComposeRule()

    private val actionable = SemanticsMatcher("actionable") {
        SemanticsActions.OnClick in it.config
    }

    private fun label(n: SemanticsNode): String =
        (n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: "") +
            (n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: "")

    @Test fun controlsAreLabeledAndLargeEnough() {
        compose.setContent {
            LiquidTheme {
                Column {
                    CardTitle("Title")
                    LiquidSwitchRow("Switch title", "desc", checked = false, enabled = true) {}
                    LiquidButton("Button", onClick = {})
                    NeedShizukuCard(onConnect = {})
                }
            }
        }
        val nodes = compose.onAllNodes(actionable).fetchSemanticsNodes()
        assertTrue("no actionable nodes", nodes.isNotEmpty())
        val min = with(compose.density) { 48.dp.toPx() } - 1f
        nodes.forEach { n ->
            assertTrue("unlabeled control at ${n.boundsInRoot}", label(n).isNotBlank())
            val b = n.touchBoundsInRoot
            assertTrue("control '${label(n)}' too small: ${b.width}x${b.height}", b.width >= min && b.height >= min)
        }
    }

    @Test fun switchRowIsOneSwitch() {
        compose.setContent { LiquidTheme { LiquidSwitchRow("Switch title", "desc", checked = true, enabled = true) {} } }
        val switches = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)).fetchSemanticsNodes()
        assertEquals(1, switches.size)
        assertTrue(label(switches[0]).contains("Switch title"))
        assertTrue(label(switches[0]).contains("desc"))
    }

    @Test fun cardTitleIsHeading() {
        compose.setContent { LiquidTheme { CardTitle("Title") } }
        assertEquals(1, compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).fetchSemanticsNodes().size)
    }
}

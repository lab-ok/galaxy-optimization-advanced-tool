package com.labok.goat.ui.components

import com.labok.goat.testing.ModuleSources
import com.labok.goat.ui.liquid.LiquidShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * UX 표준 검사(261129 UX 레퍼런스화, 원본 웹 UI ui_check에 해당). 실험실 UX 레퍼런스의 규칙을 빌드에서 지킨다.
 * - 모서리 동심: 카드 안 상자·줄 반경 = 카드 반경 − 카드 여백.
 * - 모양: 둥근 사각은 SmoothShape(초타원), 알약은 PillShape, 원은 CircleShape. 화면이 RoundedCornerShape를 직접 쓰지 않는다.
 * - 누른 표시: 앱 전체 LiquidInk(LocalIndication). 화면이 Material 물결(ripple)을 직접 쓰지 않는다.
 * - 확인 대화창: LiquidConfirmDialog. 화면이 Material AlertDialog를 직접 쓰지 않는다.
 */
class UxStandardTest {
    private val files by lazy {
        ModuleSources.javaRoots.flatMap { root -> root.walkTopDown().filter { it.extension == "kt" }.map { it.relativeTo(ModuleSources.repo).invariantSeparatorsPath to it.readText() } }
    }

    /** 표준 부품이 사는 곳(여기서는 Material 모양·대화창을 감싸 표준을 만든다). */
    private fun isCore(path: String) = path.startsWith("core/src/main/java/com/labok/goat/ui/liquid/") || path.startsWith("core/src/main/java/com/labok/goat/ui/components/")

    @Test
    fun innerRadiiAreConcentricWithCard() {
        val inner = LiquidShape.card - Gap.CardPadding
        assertEquals("안쪽 상자 반경 = 카드 반경 − 카드 여백", inner, Radius.Box)
        assertEquals("줄 반경 = 카드 반경 − 카드 여백", inner, Radius.Row)
    }

    @Test
    fun screensDoNotDrawRoundedCornerShapeDirectly() {
        val bad = files.filter { (p, s) -> !isCore(p) && p.substringAfterLast('/') !in SHAPE_EXEMPT && "RoundedCornerShape(" in s }.map { it.first }
        assertTrue("화면은 SmoothShape·PillShape·CircleShape를 쓴다(직접 RoundedCornerShape): $bad", bad.isEmpty())
    }

    @Test
    fun screensDoNotUseMaterialRipple() {
        val bad = files.filter { (p, s) -> !isCore(p) && Regex("""\bripple\(""").containsMatchIn(s) }.map { it.first }
        assertTrue("누른 표시는 앱 전체 LiquidInk를 쓴다(직접 ripple): $bad", bad.isEmpty())
    }

    @Test
    fun screensDoNotUseMaterialAlertDialog() {
        val bad = files.filter { (p, s) -> !isCore(p) && p.substringAfterLast('/') !in DIALOG_EXEMPT && Regex("""\bAlertDialog\(""").containsMatchIn(s) }.map { it.first }
        assertTrue("확인 대화창은 LiquidConfirmDialog를 쓴다(직접 AlertDialog): $bad", bad.isEmpty())
    }

    private companion object {
        /**
         * 모양 예외(이유): 플렉스 패널·대기 화면은 영상 위 유리 겹 디자인을 따로 갖고(자체 초타원 SuperellipseShape 포함),
         * 서랍은 화면 가장자리에 붙는 한쪽 둥근 판, 좁은 화면 조작 칸은 지름 비례 아이콘 모서리.
         */
        val SHAPE_EXEMPT = setOf(
            "FlexPanelUi.kt", "StandbyActivity.kt", "StandbyClocks.kt", "SuperellipseShape.kt",
            "SideDrawer.kt", "NarrowControls.kt"
        )
        /** 대화창 예외(이유): 해상도 바꾼 뒤 카운트다운 유지·되돌리기 창은 닫기 동작이 「되돌리기」라 확인 창과 짜임이 다르다. */
        val DIALOG_EXEMPT = setOf("ResolutionScreen.kt")
    }
}

package com.labok.goat.ui.components

import com.labok.goat.testing.ModuleSources
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 움직임 규칙 검사(docs/ux-reference.md 3·4장). 저사양에서도 매끄럽고 화면마다 움직임이 같게 하려는 규칙이다.
 * - 끝없이 도는 애니메이션은 쉬는 동안에도 매 프레임 다시 그린다. 설명 그림은 artLoop(6초 뒤 멈춤)을 쓰고,
 *   계속 움직여야 하는 화면(대기 화면 시계·앰비언트·미디어 패널)만 예외로 둔다.
 * - 나타남·감춤·펼침은 LiquidMotion의 시간·곡선을 쓴다. 기본값(fadeIn() 등)은 Material 스프링이라 화면마다 박자가 달라진다.
 * - 화면·단계 전환은 옆으로 밀지 않고 흐려짐과 떠오름으로 바꾼다.
 * - 흐림은 값을 구성 중에 읽는 Modifier.blur로 움직이지 않는다(흐려지는 동안 화면 전체를 다시 구성한다). graphicsLayer에서 읽는다.
 * - 곡선은 LiquidMotion의 표에 있는 것만 쓴다.
 */
class MotionGuideTest {
    private val uiDirs = ModuleSources.javaRoots.map { File(it, "com/labok/goat/ui") }.filter { it.isDirectory }
    private fun uiFiles() = uiDirs.asSequence().flatMap { it.walkTopDown() }.filter { it.extension == "kt" }
    private fun rel(f: File) = f.path.substringAfter("com/labok/goat/ui/")

    /** 계속 움직이는 것이 기능인 화면(대기 화면·앰비언트·미디어 패널). */
    private val alwaysMoving = listOf("StandbyClocks.kt", "StandbyActivity.kt", "AmbientScreen.kt", "FlexPanelUi.kt")

    private fun scan(rules: List<Pair<Regex, String>>, skip: List<String> = emptyList()): List<String> =
        uiFiles().filter { f -> skip.none { it in f.path } }.flatMap { f ->
            f.readLines().mapIndexedNotNull { i, line ->
                if (line.trimStart().startsWith("//") || line.trimStart().startsWith("*")) return@mapIndexedNotNull null
                rules.firstOrNull { (re, _) -> re.containsMatchIn(line) }?.let { (_, why) -> "${rel(f)}:${i + 1} $why" }
            }
        }.toList()

    @Test
    fun noEndlessLoopsOutsideAlwaysMovingScreens() {
        assertTrue("UI 소스를 찾지 못함: ${ModuleSources.javaRoots}", uiDirs.isNotEmpty())
        val problems = scan(
            listOf(
                Regex("""rememberInfiniteTransition\(""") to "끝없는 애니메이션 대신 artLoop(6초 뒤 멈춤)",
                Regex("""infiniteRepeatable\(""") to "끝없는 애니메이션 대신 artLoop(6초 뒤 멈춤)"
            ),
            skip = alwaysMoving
        )
        assertTrue("쉬는 동안 다시 그리는 애니메이션:\n" + problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun transitionsUseLiquidMotionTokens() {
        val problems = scan(
            listOf(
                Regex("""\b(fadeIn|fadeOut|expandVertically|shrinkVertically|expandHorizontally|shrinkHorizontally|scaleIn|scaleOut)\(\)""") to "LiquidMotion 시간·곡선을 넣는다(LiquidExpand 등)",
                Regex("""\b(slideInVertically|slideOutVertically)\s*\{""") to "LiquidMotion 시간·곡선을 넣는다",
                Regex("""animateContentSize\(\)""") to "animateContentSize(tween(LiquidMotion.EXPAND_MS, easing = LiquidMotion.Soft))",
                Regex("""\b(slideInHorizontally|slideOutHorizontally)\b""") to "옆으로 미는 전환 대신 흐려짐·떠오름(liquidNav)"
            ),
            skip = alwaysMoving
        )
        assertTrue("움직임 표준 위반:\n" + problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun blurIsReadInDrawPhase() {
        val problems = scan(listOf(Regex("""\.blur\(""") to "흐림 값은 graphicsLayer { renderEffect }에서 읽는다"), skip = alwaysMoving)
        assertTrue("구성 중에 읽는 흐림:\n" + problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun easingCurvesComeFromLiquidMotion() {
        val problems = scan(listOf(Regex("""CubicBezierEasing\(""") to "곡선은 LiquidMotion 표에서 고른다"), skip = alwaysMoving + "LiquidMotion.kt")
        assertTrue("표 밖 곡선:\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}

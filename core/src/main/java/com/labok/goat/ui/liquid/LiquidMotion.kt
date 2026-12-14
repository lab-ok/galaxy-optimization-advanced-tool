package com.labok.goat.ui.liquid

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/**
 * 움직임 표준(원본 웹 UI apps/ui/docs/foundations/motion.md 「같은 종류 조작의 길이」·「곡선」 표).
 * 같은 종류의 움직임은 아래 값 하나만 쓴다. 다른 값이 필요하면 여기에 이유와 함께 더한다.
 * 그림(일러스트)·시계·반복 깜빡임처럼 조작이 아닌 장식 움직임은 대상이 아니다.
 */
object LiquidMotion {
    /** 출렁 복귀: 누름 뒤 복귀 (.3,1.7,.5,1) */
    val Bounce: Easing = CubicBezierEasing(0.3f, 1.7f, 0.5f, 1f)
    /** 방울 미끄러짐: 선택 방울 이동 (.3,1.5,.5,1) */
    val Slide: Easing = CubicBezierEasing(0.3f, 1.5f, 0.5f, 1f)
    /** 나타남: 카드·판 안 내용 떠오름 (.3,1.4,.5,1) */
    val Appear: Easing = CubicBezierEasing(0.3f, 1.4f, 0.5f, 1f)
    /** 부드러운 감속: 높이 펼침·잉크 번짐·막대 채움 (.2,.9,.3,1) */
    val Soft: Easing = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1f)
    /** 화면 전환: 테마 전환·번짐 (.3,.75,.2,1) */
    val Reveal: Easing = CubicBezierEasing(0.3f, 0.75f, 0.2f, 1f)
    /** 줄인 출렁: 카드 흐름(카드 옮김·높이 바뀜) (.3,1.25,.5,1) */
    val Calm: Easing = CubicBezierEasing(0.3f, 1.25f, 0.5f, 1f)
    /** CSS ease: 투명도 나타남·감춤 (.25,.1,.25,1) */
    val Ease: Easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    /** 누르는 순간 0.08초 */
    const val PRESS_MS = 80
    /** 손을 빨리 떼도 누른 모습을 두는 최소 시간(holdPress) 0.14초 */
    const val HOLD_MIN_MS = 140
    /** 내용 나타남(투명도) 0.25초 Ease */
    const val FADE_IN_MS = 250
    /** 내용 감춤(투명도) 0.2초 Ease */
    const val FADE_OUT_MS = 200
    /** 높이·판 펼침 0.3초 Soft(줄 때 0.5초) */
    const val EXPAND_MS = 300
    const val COLLAPSE_MS = 500
    /** 잉크 원 번짐 0.48초 Soft */
    const val INK_MS = 480
    /** 막대 채움 폭 0.4초 Soft */
    const val BAR_MS = 400
    /** 선택 방울 이동 0.55초 Slide */
    const val SLIDE_MS = 550
    /** 나타남 0.6초 Appear */
    const val APPEAR_MS = 600
    /** 화면 전환 번짐 0.7초 Reveal */
    const val REVEAL_MS = 700
    /** 메뉴 이동에서 이전 화면이 사라지는 시간 0.3초 Ease(새 화면은 [APPEAR_MS] 나타남) */
    const val NAV_OUT_MS = 300
}

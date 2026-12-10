package com.labok.goat.domain

/**
 * 앱별 화면 크기(삼성 앱 화면 크게/작게) 규칙. 실기기(One UI 9) services.jar에서 확인한 동작을 그대로 옮긴다.
 * - 받는 값: [STEPS]와 0(기본, 앱별 설정 지움). 그 밖의 값은 시스템이 거절한다.
 * - 읽기 함수는 320을 360으로 돌려준다. 실제 적용은 320이므로 GOAT가 정한 값으로 바로잡아 보여 준다.
 */
object AppDensityPolicy {
    /** MultiTaskingAppCompatDensityOverrides.SUPPORTED_VALUES */
    val STEPS = listOf(320, 360, 420, 450, 480, 510)

    fun isAllowed(dpi: Int) = dpi == 0 || dpi in STEPS

    /**
     * 알림 버튼 한 번에 갈 다음 값. [base]는 지금 실제 크기(기본이면 시스템 DPI), [step]은 -1(작게)·0(기본)·1(크게).
     * 더 갈 곳이 없으면 null.
     */
    fun next(base: Int, step: Int): Int? = when {
        step == 0 -> 0
        step < 0 -> STEPS.lastOrNull { it < base }
        else -> STEPS.firstOrNull { it > base }
    }

    /** 태블릿(두 칸) 화면이 켜지는 최소 너비. 안드로이드가 큰 화면으로 보는 기준(sw720dp)과 같다. */
    const val TABLET_DP = 720

    /**
     * 「태블릿 화면으로 보기」에 쓸 값: 화면 짧은 변 [swPx]에서 최소 너비가 [TABLET_DP] 이상이 되는 단계 중 가장 큰 DPI
     * (글자가 가장 덜 작아진다). 이미 기기 화면이 그만큼 넓거나([systemSwDp]) 어느 단계로도 닿지 않으면(접힌 화면) null.
     */
    fun tabletDpi(swPx: Int, systemSwDp: Int): Int? {
        if (systemSwDp >= TABLET_DP || swPx <= 0) return null
        return STEPS.filter { swPx * 160f / it >= TABLET_DP }.maxOrNull()
    }

    /** 읽은 값([reported])을 보여 줄 값으로. GOAT가 320으로 정해 두었는데 360으로 읽히면 320. */
    fun shown(reported: Int, mine: Int?): Int = if (reported == 360 && mine == 320) 320 else reported
}

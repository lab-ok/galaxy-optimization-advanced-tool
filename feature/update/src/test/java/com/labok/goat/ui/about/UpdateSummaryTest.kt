package com.labok.goat.ui.about

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateSummaryTest {
    private val notes = "<sub>번거로운 단계를 줄였습니다. / Fewer steps.</sub>\n\n#### 변경 / Changed\n\n- <sub>a / b</sub>"

    @Test fun stripsTagsAndPicksKorean() = assertEquals("번거로운 단계를 줄였습니다.", firstLine(notes, korean = true))

    @Test fun picksEnglish() = assertEquals("Fewer steps.", firstLine(notes, korean = false))

    @Test fun oldPlainNotesUnchanged() = assertEquals("한 줄 요약", firstLine("## 제목\n- 한 줄 요약", korean = true))
}

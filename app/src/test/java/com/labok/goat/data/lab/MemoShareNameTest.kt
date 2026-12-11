package com.labok.goat.data.lab

import java.text.SimpleDateFormat
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class MemoShareNameTest {
    private val at = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("2026-12-11 21:05")!!

    @Test fun usesFirstLineAsSummary() =
        assertEquals("261211_2105_회의 메모 다음 주 일정 정리", MemoShare.fileName("\n  회의 메모   다음 주 일정 정리\n둘째 줄", at))

    @Test fun cutsLongSummaryAndStripsIllegalChars() =
        assertEquals("261211_2105_a b c 가나다라마바사아자차카타파하", MemoShare.fileName("a/b:c*가나다라마바사아자차카타파하 abcdef", at))

    @Test fun emptyTextGivesOnlyTimestamp() = assertEquals("261211_2105", MemoShare.fileName("   \n ", at))
}

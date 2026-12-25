package com.labok.goat.data.tweaks

import org.junit.Assert.assertEquals
import org.junit.Test

class PowerSaveRefreshTest {
    private val u = PowerSaveRefresh.Item.UNLOCK_120
    private val b = PowerSaveRefresh.Item.BACKGROUND_DATA

    @Test fun onWritesTargetValue() {
        assertEquals(listOf("settings put global restricted_device_performance 1,1"), PowerSaveRefresh.plan(u, true, false, null))
        assertEquals(listOf("settings put global low_power_back_data_off 0"), PowerSaveRefresh.plan(b, true, true, "1"))
    }

    @Test fun offRestoresOriginal() {
        assertEquals(listOf("settings put global restricted_device_performance 1,0"), PowerSaveRefresh.plan(u, false, true, "1,0"))
    }

    @Test fun offDeletesKeyThatDidNotExist() {
        assertEquals(listOf("settings delete global low_power_back_data_off"), PowerSaveRefresh.plan(b, false, true, null))
    }

    @Test fun offWithoutGoatChangeDoesNothing() {
        assertEquals(emptyList<String>(), PowerSaveRefresh.plan(u, false, false, "1,0"))
    }

    @Test fun reappliesOnlyWhenCpuLimitStillOn() {
        assertEquals(true, PowerSaveRefresh.reapplyTarget(u, true, "1,0"))
        assertEquals(false, PowerSaveRefresh.reapplyTarget(u, true, "0,0"))
        assertEquals(false, PowerSaveRefresh.reapplyTarget(u, true, "1,1"))
        assertEquals(false, PowerSaveRefresh.reapplyTarget(u, false, "1,0"))
        assertEquals(true, PowerSaveRefresh.reapplyTarget(b, true, "1"))
        assertEquals(false, PowerSaveRefresh.reapplyTarget(b, true, "0"))
    }

    @Test fun offSucceedsWhenUnlockValueIsGoneEvenIfSamsungRewroteIt() {
        // S23 Android 17: 처음 값 1,0으로 되돌린 직후 다시 읽으면 다른 값이었다. 켠 값만 아니면 꺼진 것이다
        assertEquals(true, PowerSaveRefresh.verified(u, false, "1"))
        assertEquals(true, PowerSaveRefresh.verified(u, false, "1,0"))
        assertEquals(true, PowerSaveRefresh.verified(u, false, null))
        assertEquals(false, PowerSaveRefresh.verified(u, false, "1,1"))
        assertEquals(true, PowerSaveRefresh.verified(u, true, "1,1"))
        assertEquals(false, PowerSaveRefresh.verified(u, true, "1,0"))
    }

    @Test fun topRateRemembersHighRateDuringPowerSaving() {
        assertEquals(120, RefreshRate.top(60, 120))
        assertEquals(120, RefreshRate.top(120, 0))
        assertEquals(60, RefreshRate.top(60, 0))
        assertEquals(90, RefreshRate.top(90, 120))
    }

    @Test fun unlockIsHiddenOnAndroid17UnlessGoatTurnedItOn() {
        assertEquals(true, PowerSaveRefresh.shown(u, 36, false))
        assertEquals(false, PowerSaveRefresh.shown(u, 37, false))
        assertEquals(true, PowerSaveRefresh.shown(u, 37, true))
        assertEquals(true, PowerSaveRefresh.shown(b, 37, false))
    }

    @Test fun keepStopsAfterFrequentResets() {
        // 폴드8 진단: 01:52:33, 01:52:44, 01:52:48에 연달아 되돌려짐
        var r = PowerSaveRefresh.recentResets(emptyList(), 33_000)
        assertEquals(false, PowerSaveRefresh.shouldStop(r))
        r = PowerSaveRefresh.recentResets(r, 44_000)
        assertEquals(false, PowerSaveRefresh.shouldStop(r))
        r = PowerSaveRefresh.recentResets(r, 48_000)
        assertEquals(true, PowerSaveRefresh.shouldStop(r))
    }

    @Test fun keepContinuesWhenResetsAreFarApart() {
        val hour = 3_600_000L
        var r = emptyList<Long>()
        repeat(5) { i -> r = PowerSaveRefresh.recentResets(r, i * hour); assertEquals(1, r.size) }
        // 시계가 뒤로 간 기록은 세지 않는다
        assertEquals(listOf(hour), PowerSaveRefresh.recentResets(listOf(5 * hour), hour))
    }

    @Test fun refreshMenuStaysInSamsungPowerSavingWhenTopRateIsUnknown() {
        assertEquals(true, RefreshRate.unknownInPowerSave(60, samsung = true, powerSave = true))
        assertEquals(false, RefreshRate.unknownInPowerSave(60, samsung = true, powerSave = false))
        assertEquals(false, RefreshRate.unknownInPowerSave(60, samsung = false, powerSave = true))
        assertEquals(false, RefreshRate.unknownInPowerSave(120, samsung = true, powerSave = true))
    }
}

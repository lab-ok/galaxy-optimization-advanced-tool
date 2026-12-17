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
}

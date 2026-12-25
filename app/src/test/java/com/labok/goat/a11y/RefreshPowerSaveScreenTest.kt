package com.labok.goat.a11y

import android.app.Application
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.labok.goat.core.R
import com.labok.goat.data.tweaks.PowerSaveRefresh
import com.labok.goat.ui.liquid.LiquidTheme
import com.labok.goat.ui.nav.FeatureSupport
import com.labok.goat.ui.nav.NavItem
import com.labok.goat.ui.tweaks.RefreshScreen
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowBuild
import org.robolectric.util.ReflectionHelpers

/** 삼성 절전 모드에서 주사율 화면과 메뉴가 어떻게 보이는지(60Hz만 알려 주는 화면). 그림 없이 문구만 본다. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class RefreshPowerSaveScreenTest {
    @get:Rule val compose = createComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val sdk = Build.VERSION.SDK_INT

    @Before fun samsungWithUnlockedValue() {
        ShadowBuild.setManufacturer("samsung")
        Settings.Global.putString(app.contentResolver, PowerSaveRefresh.PERF, PowerSaveRefresh.UNLOCKED)
    }

    @After fun restoreSdk() = ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", sdk)

    private fun powerSave(on: Boolean) = shadowOf(app.getSystemService(PowerManager::class.java)).setIsPowerSaveMode(on)

    private fun open() = compose.setContent { LiquidTheme { RefreshScreen(PaddingValues()) {} } }

    /** 목록에서 [id] 문구가 있는 데까지 내린다(없으면 실패). */
    private fun assertShown(id: Int) {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(app.getString(id), substring = true))
    }

    private fun count(id: Int) = compose.onAllNodesWithText(app.getString(id), substring = true).fetchSemanticsNodes().size

    @Test fun menuStaysWhilePowerSavingHidesTheTopRate() {
        powerSave(true)
        assertEquals(true, FeatureSupport.visible(app, NavItem.REFRESH))
        powerSave(false)
        assertEquals(false, FeatureSupport.visible(app, NavItem.REFRESH))
    }

    @Test fun unknownTopRateIsExplained() {
        powerSave(true)
        open()
        assertShown(R.string.refresh_power_save_body)
        assertEquals(0, count(R.string.refresh_unsupported_title))
        assertShown(R.string.tweaks_psm_unlock)
    }

    @Test fun android17ExplainsInsteadOfOfferingUnlock() {
        powerSave(true)
        ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", 37)
        open()
        assertShown(R.string.tweaks_psm_body_no_unlock)
        assertShown(R.string.tweaks_psm_bg)
        assertEquals(0, count(R.string.tweaks_psm_unlock_desc))
    }
}

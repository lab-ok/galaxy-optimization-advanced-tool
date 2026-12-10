package com.labok.goat.ui.tweaks

import com.labok.goat.ui.components.CardTitle
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.labok.goat.core.R
import com.labok.goat.data.display.CoverScreen
import com.labok.goat.data.display.DisplayDensity
import com.labok.goat.data.display.DpiManager
import com.labok.goat.data.log.LogRepository
import com.labok.goat.ui.components.Gap
import com.labok.goat.ui.liquid.GlassCard
import com.labok.goat.ui.liquid.LiquidButton
import com.labok.goat.ui.liquid.LiquidSlider
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 플립 커버 화면 DPI(이슈 #1, 261130): 커버 화면(디스플레이 1번)의 밀도만 따로 바꾸고 되돌린다. 큰 화면 자동 맞춤과는 별개다.
 * 값은 시스템이 기억해 재부팅 뒤에도 남는다.
 */
@Composable
fun CoverDpiCard(cover: DisplayDensity) {
    val c = LocalLiquid.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var current by remember { mutableStateOf(cover.override) }
    var value by remember { mutableIntStateOf(cover.override ?: cover.physical) }
    val range = remember { CoverScreen.range(cover.physical) }
    fun result(ok: Boolean, what: String) {
        LogRepository.from(context).add("커버 화면 DPI: $what ${if (ok) "성공" else "실패"}")
        Toast.makeText(context, if (ok) context.getString(R.string.cover_dpi_done) else context.getString(R.string.cover_dpi_failed), Toast.LENGTH_SHORT).show()
    }
    GlassCard {
        CardTitle(stringResource(R.string.cover_dpi_title))
        Text(stringResource(R.string.cover_dpi_body, cover.physical), color = c.muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(Gap.Item))
        LiquidSlider(
            value = value,
            range = range,
            onValueChange = { value = (it / 10) * 10 },
            onValueChangeFinished = {
                val dpi = value
                scope.launch {
                    val ok = withContext(Dispatchers.IO) { DpiManager(context).applyTo(cover.id, dpi).success }
                    if (ok) current = dpi
                    result(ok, "$dpi dpi")
                }
            },
            valueText = { "$it dpi" },
            description = stringResource(R.string.cover_dpi_slider)
        )
        Spacer(Modifier.height(Gap.Item))
        LiquidButton(stringResource(R.string.cover_dpi_reset), primary = false, enabled = current != null, modifier = Modifier.fillMaxWidth(), onClick = {
            scope.launch {
                val ok = withContext(Dispatchers.IO) { DpiManager(context).clearFor(cover.id).success }
                if (ok) {
                    current = null
                    value = cover.physical
                }
                result(ok, "reset")
            }
        })
    }
}

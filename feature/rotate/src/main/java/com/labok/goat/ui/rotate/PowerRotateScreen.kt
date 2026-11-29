package com.labok.goat.ui.rotate

import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.labok.goat.core.R
import com.labok.goat.data.rotate.PowerRotate
import com.labok.goat.data.rotate.ShakeRotate
import com.labok.goat.data.shizuku.ShizukuAccess
import com.labok.goat.ui.art.ArtCanvas
import com.labok.goat.ui.art.artLabel
import com.labok.goat.ui.art.artLoop
import com.labok.goat.ui.components.ContentMaxWidth
import com.labok.goat.ui.components.Gap
import com.labok.goat.ui.components.HelpTopic
import com.labok.goat.ui.components.SheetColumn
import com.labok.goat.ui.components.featurePadding
import com.labok.goat.ui.liquid.GlassCard
import com.labok.goat.ui.liquid.LiquidButton
import com.labok.goat.ui.liquid.LiquidRadioGroup
import com.labok.goat.ui.liquid.LiquidRadioRow
import com.labok.goat.ui.liquid.LiquidSwitchRow
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.Text
import com.labok.goat.ui.shizuku.ShizukuGuide
import com.labok.goat.ui.text.Copy

/** 기여자(PR #2). 화면 맨 아래에 이름을 남기고 누르면 GitHub 프로필을 연다(11-12 소장님: 그게 예의). */
private const val CONTRIBUTOR = "Arc-Jung"
private const val CONTRIBUTOR_URL = "https://github.com/Arc-Jung"

/**
 * 전원 버튼 회전([PowerRotate]): 볼륨 버튼 회전과 같은 짜임. 소개·켜기 카드, 준비가 안 됐을 때만 보이는 준비 카드,
 * 세 번 누를 때 동작 카드, 맨 아래 기여자 표시.
 */
@Composable
fun PowerRotateScreen(contentPadding: PaddingValues, onGuide: () -> Unit) {
    val context = LocalContext.current
    val c = LocalLiquid.current
    var enabled by remember { mutableStateOf(PowerRotate.enabled(context)) }
    var permitted by remember { mutableStateOf(ShakeRotate.canWrite(context)) }
    var autoOn by remember { mutableStateOf(ShakeRotate.autoRotateOn(context)) }
    var mode by remember { mutableStateOf(PowerRotate.mode(context)) }
    var showShizuku by remember { mutableStateOf(false) }
    val shizuku by ShizukuAccess.status.collectAsStateWithLifecycle()
    val status by PowerRotate.status.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        enabled = PowerRotate.enabled(context)
        permitted = ShakeRotate.canWrite(context)
        autoOn = ShakeRotate.autoRotateOn(context)
        onPauseOrDispose { }
    }
    // 세 번 눌러 바뀐 자동 회전을 화면에도 바로 보인다
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { autoOn = ShakeRotate.autoRotateOn(context) }
        }
        context.contentResolver.registerContentObserver(Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION), false, observer)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    // 감지가 이미 돌고 있으면 Shizuku가 꺼져 있어도 준비된 것이다
    val listening = status == PowerRotate.Status.LISTENING
    val ready = permitted && (listening || shizuku == ShizukuAccess.State.READY)
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = featurePadding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(Gap.Card),
        modifier = Modifier.fillMaxWidth()
    ) {
        item(key = "intro") {
            Box(Modifier.widthIn(max = ContentMaxWidth)) {
                GlassCard {
                    Text(stringResource(R.string.power_rotate_title), fontWeight = FontWeight.SemiBold, color = c.ink)
                    Text(stringResource(R.string.power_rotate_body), color = c.muted, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(Gap.Item))
                    PowerRotateArt()
                    Spacer(Modifier.height(Gap.Item))
                    LiquidSwitchRow(stringResource(R.string.power_rotate_on), stringResource(R.string.power_rotate_on_desc), enabled, enabled || ready) {
                        enabled = it
                        PowerRotate.setEnabled(context, it)
                    }
                }
            }
        }
        if (!ready) {
            item(key = "setup") {
                Box(Modifier.widthIn(max = ContentMaxWidth)) {
                    GlassCard {
                        if (!permitted) {
                            Text(Copy.STATUS_NEED_SETUP, fontWeight = FontWeight.SemiBold, color = c.ink)
                            Text(Copy.TODO_SETUP_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(Gap.Item))
                            LiquidButton(Copy.MENU_GUIDE, onClick = onGuide, modifier = Modifier.fillMaxWidth())
                        }
                        if (shizuku != ShizukuAccess.State.READY) {
                            if (!permitted) Spacer(Modifier.height(Gap.Section))
                            Text(stringResource(R.string.power_rotate_connect), fontWeight = FontWeight.SemiBold, color = c.ink)
                            Text(stringResource(R.string.power_rotate_need_shizuku), color = c.muted, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(Gap.Item))
                            LiquidButton(stringResource(R.string.power_rotate_connect), onClick = { showShizuku = !showShizuku }, modifier = Modifier.fillMaxWidth())
                            if (showShizuku) {
                                Spacer(Modifier.height(Gap.Item))
                                ShizukuGuide(shizuku, stringResource(R.string.power_rotate_permission))
                            }
                        }
                    }
                }
            }
        }
        item(key = "action") {
            Box(Modifier.widthIn(max = ContentMaxWidth)) {
                GlassCard {
                    Text(stringResource(R.string.power_rotate_action), color = c.ink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(Gap.Item))
                    LiquidRadioGroup {
                        LiquidRadioRow(
                            stringResource(R.string.power_rotate_mode_toggle),
                            stringResource(R.string.power_rotate_mode_toggle_body),
                            mode == PowerRotate.Mode.TOGGLE,
                            true
                        ) { mode = PowerRotate.Mode.TOGGLE; PowerRotate.setMode(context, mode) }
                        LiquidRadioRow(
                            stringResource(R.string.power_rotate_mode_once),
                            stringResource(R.string.power_rotate_mode_once_body),
                            mode == PowerRotate.Mode.ONCE,
                            true
                        ) { mode = PowerRotate.Mode.ONCE; PowerRotate.setMode(context, mode) }
                    }
                    Spacer(Modifier.height(Gap.Section))
                    // 꺼져 있으면 자동 회전 상태만, 켜져 있으면 감지 상태도 함께 보인다
                    val rotation = stringResource(if (autoOn) R.string.power_rotate_auto_on else R.string.power_rotate_locked)
                    val detect = when {
                        listening -> R.string.power_rotate_listening
                        status == PowerRotate.Status.ERROR -> R.string.power_rotate_input_error
                        else -> R.string.power_rotate_waiting
                    }
                    Text(
                        if (enabled) stringResource(R.string.power_rotate_now_fmt, rotation, stringResource(detect)) else stringResource(R.string.power_rotate_now_one_fmt, rotation),
                        color = if (enabled && status == PowerRotate.Status.ERROR) c.danger else c.ink,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
        item(key = "credit") {
            Text(
                stringResource(R.string.power_rotate_credit, "@$CONTRIBUTOR"),
                color = c.muted,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .fillMaxWidth()
                    .clickable { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(CONTRIBUTOR_URL))) } }
                    .padding(vertical = Gap.Item)
            )
        }
    }
}

private fun ease(x: Float) = x * x * (3 - 2 * x)

/**
 * 전원 버튼 회전 그림: 옆면 전원 버튼 옆에 잉크 방울 세 개가 차례로 맺히면 폰이 가로로 돌았다가 돌아온다.
 * 방울은 버튼에 붙어 함께 돌며 사라진다. 동작 줄이기면 방울 세 개가 맺힌 세로 장면에서 멈춘다.
 */
@Composable
fun PowerRotateArt() {
    val t = artLoop(3600)
    ArtCanvas(170.dp) { c, tm ->
        val still = t >= 1f
        // 0~0.36 방울 세 개, 0.42~0.62 돌기, 0.62~0.8 머묾, 0.8~0.96 되돌기
        val k = when {
            still || t < 0.42f -> 0f
            t < 0.62f -> ease((t - 0.42f) / 0.2f)
            t < 0.8f -> 1f
            t < 0.96f -> 1f - ease((t - 0.8f) / 0.16f)
            else -> 0f
        }
        val fade = if (still) 1f else 1f - ease(((t - 0.44f) / 0.14f).coerceIn(0f, 1f))
        val center = Offset(size.width / 2, size.height / 2)
        val ph = 120.dp.toPx()
        val pw = ph * 0.6f
        val tl = Offset(center.x - pw / 2, center.y - ph / 2)
        val button = Offset(center.x + pw / 2 + 2.dp.toPx(), center.y - ph * 0.12f)
        rotate(-90f * k, center) {
            drawRoundRect(c.surface, tl, Size(pw, ph), CornerRadius(ph * 0.09f))
            drawRoundRect(c.ink, tl, Size(pw, ph), CornerRadius(ph * 0.09f), style = Stroke(2.dp.toPx()))
            val bw = 3.dp.toPx()
            drawRoundRect(c.ink, Offset(button.x - bw / 2, button.y - ph * 0.07f), Size(bw, ph * 0.14f), CornerRadius(bw / 2))
            val r = 9.dp.toPx()
            repeat(3) { i ->
                val start = 0.04f + 0.11f * i
                val grow = if (still) 1f else ease(((t - start) / 0.08f).coerceIn(0f, 1f))
                if (grow > 0f && fade > 0f) {
                    val p = Offset(button.x + 14.dp.toPx() + i * (2 * r + 5.dp.toPx()) + r, button.y)
                    drawCircle(c.ink.copy(alpha = fade), r * grow, p)
                    if (grow > 0.6f) artLabel(tm, "${i + 1}", p, c.onInk.copy(alpha = fade), sizeSp = 11, bold = true)
                }
            }
        }
    }
}

/** 사용 방법(점 세 개 메뉴 → 사용 방법). */
@Composable
fun PowerRotateHelpSheet() {
    SheetColumn(title = Copy.MENU_HELP) {
        HelpTopic(stringResource(R.string.tweaks_help_what_title), stringResource(R.string.power_rotate_body) + "\n" + stringResource(R.string.power_rotate_on_desc)) { PowerRotateArt() }
        HelpTopic(stringResource(R.string.power_rotate_help_modes_title), stringResource(R.string.power_rotate_help_modes_body))
        HelpTopic(stringResource(R.string.power_rotate_help_permission_title), stringResource(R.string.power_rotate_permission))
        HelpTopic(stringResource(R.string.power_rotate_help_side_title), stringResource(R.string.power_rotate_note))
    }
}

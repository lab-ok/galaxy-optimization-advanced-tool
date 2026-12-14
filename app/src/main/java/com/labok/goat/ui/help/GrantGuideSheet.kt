package com.labok.goat.ui.help

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.ui.platform.LocalDensity
import com.labok.goat.ui.components.ConnectWithoutShizukuButton
import com.labok.goat.ui.components.CardTitle
import com.labok.goat.ui.liquid.LiquidExpand
import com.labok.goat.ui.liquid.LiquidMotion
import com.labok.goat.ui.liquid.SmoothShape
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.labok.goat.R
import com.labok.goat.data.lab.withoutGoat
import com.labok.goat.data.shizuku.ShizukuAccess
import com.labok.goat.ui.about.DeveloperProfile
import com.labok.goat.ui.art.ConnectionIllustration
import com.labok.goat.ui.art.GuideSceneArt
import com.labok.goat.ui.components.CommandBox
import com.labok.goat.ui.components.Gap
import com.labok.goat.ui.components.Radius
import com.labok.goat.ui.components.SheetColumn
import com.labok.goat.ui.components.Space
import com.labok.goat.ui.components.copyText
import com.labok.goat.ui.components.openDeveloperOptions
import com.labok.goat.ui.liquid.GlassCard
import com.labok.goat.ui.liquid.LiquidButton
import com.labok.goat.ui.liquid.LiquidChips
import com.labok.goat.ui.liquid.LiquidDots
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.Text
import com.labok.goat.ui.shizuku.ShizukuGuide
import com.labok.goat.ui.text.Copy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 최초 권한 부여 마법사. 연결 방식과 PC 운영체제를 고르면 단계를 하나씩 보여 준다.
 * 명령·링크는 복사할 수 있고, 전체 안내를 메일·메신저로 PC에 보낼 수 있다.
 * 앱은 ADB에 접속하지 않으며, [hasPermission]이 true가 되면 완료 화면을 보여 준다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GrantGuideSheet(hasPermission: Boolean, onCopied: () -> Unit) {
    val context = LocalContext.current
    // 권한 받는 방법: GOAT 자체 연결(다른 앱 없이, 기본) · Shizuku · PC의 adb
    val shizuku by ShizukuAccess.status.collectAsStateWithLifecycle()
    var viaGoat by rememberSaveable { mutableStateOf(shizuku == ShizukuAccess.State.NOT_INSTALLED) }
    var viaShizuku by rememberSaveable { mutableStateOf(shizuku != ShizukuAccess.State.NOT_INSTALLED) }
    var grantError by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { ShizukuAccess.watch(context) }
    // Shizuku가 켜지고 GOAT를 허용하면 바로 권한을 스스로 부여한다(화면은 주기 확인으로 완료를 알아차린다)
    LaunchedEffect(shizuku, hasPermission, viaShizuku) {
        if (viaShizuku && !hasPermission && shizuku == ShizukuAccess.State.READY) {
            grantError = !withContext(Dispatchers.IO) { ShizukuAccess.grantSecureSettings(context) }
        }
    }
    var connection by rememberSaveable { mutableStateOf(GrantGuideContent.Connection.WIRELESS) }
    var os by rememberSaveable { mutableStateOf(GrantGuideContent.PcOs.WINDOWS) }
    var index by rememberSaveable(connection, os) { mutableIntStateOf(0) }
    val steps = GrantGuideContent.steps(connection, os)
    val copy: (String) -> Unit = {
        if (copyText(context, it, "adb")) onCopied()
    }

    SheetColumn(modifier = Modifier.animateContentSize(tween(LiquidMotion.EXPAND_MS, easing = LiquidMotion.Soft))) {
        Text(Copy.MENU_GUIDE, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = LocalLiquid.current.ink)
        Text(
            stringResource(R.string.help_guide_persist),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Gap.Card))
        // PC와 폰 그림은 PC로 할 때만 보인다(Shizuku는 PC 없이 폰만으로 하므로 PC 그림이 오히려 헷갈렸다)
        if ((!viaShizuku && !viaGoat) || hasPermission) ConnectionIllustration(wireless = connection == GrantGuideContent.Connection.WIRELESS, done = hasPermission)

        AnimatedVisibility(visible = hasPermission, enter = fadeIn(tween(LiquidMotion.FADE_IN_MS, easing = LiquidMotion.Ease)) + scaleIn(tween(LiquidMotion.APPEAR_MS, easing = LiquidMotion.Appear), initialScale = 0.9f)) {
            Column {
                Spacer(Modifier.height(Gap.Item))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    // 다크 테마에서는 primaryContainer가 시트 바탕과 거의 같아 카드가 묻혔다(조합 점검). 다른 카드처럼 테두리를 둔다
                    border = BorderStroke(1.dp, LocalLiquid.current.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(Gap.CardPadding), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(Space.IconText))
                        Column {
                            Text(stringResource(R.string.help_guide_done_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(stringResource(R.string.help_guide_done_body), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (!hasPermission) {
            Spacer(Modifier.height(Gap.Section))
            // 네 가지 방법을 고른다: Shizuku 없이(GOAT 자체 연결) · Shizuku · PC 무선 디버깅 · PC USB 케이블
            Label(stringResource(R.string.help_guide_method))
            val method = if (viaGoat) {
                0
            } else if (viaShizuku) {
                1
            } else if (connection == GrantGuideContent.Connection.WIRELESS) {
                2
            } else {
                3
            }
            Choice(listOf(0, 1, 2, 3), method, {
                listOf(Copy.text(R.string.help_guide_method_goat), "Shizuku", Copy.text(R.string.help_guide_method_pc_wireless), Copy.text(R.string.help_guide_method_pc_usb))[it]
            }) {
                viaGoat = it == 0
                viaShizuku = it == 1
                if (it == 2) connection = GrantGuideContent.Connection.WIRELESS
                if (it == 3) connection = GrantGuideContent.Connection.USB
            }
            Spacer(Modifier.height(Gap.Item))
            Text(
                listOf(
                    stringResource(R.string.help_guide_method_goat_body),
                    stringResource(R.string.help_guide_method_shizuku_body),
                    stringResource(R.string.help_guide_method_wireless_body),
                    stringResource(R.string.help_guide_method_usb_body)
                )[method],
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!hasPermission && viaGoat) {
            Spacer(Modifier.height(Gap.Section))
            // 단계 안내는 GOAT가 알림으로 한다. 연결되면 앱이 권한을 스스로 받고, 이 화면은 주기 확인으로 완료를 알아차린다
            ConnectWithoutShizukuButton(primary = true)
        }
        if (!hasPermission && viaShizuku) {
            Spacer(Modifier.height(Gap.Section))
            ShizukuGuide(
                shizuku,
                intro = stringResource(R.string.help_guide_shizuku_intro)
            )
            if (grantError) {
                Text(
                    stringResource(R.string.help_guide_shizuku_failed),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        if (!hasPermission && !viaShizuku && !viaGoat) {
            Spacer(Modifier.height(Gap.Item))
            Label(stringResource(R.string.help_guide_pc_os))
            Choice(GrantGuideContent.PcOs.entries, os, { it.label }) { os = it }

            Spacer(Modifier.height(Gap.Section))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Between)) {
                LiquidButton(stringResource(R.string.help_guide_send_pc), modifier = Modifier.weight(1f), onClick = { shareGuide(context, connection, os) }, primary = false)
                LiquidButton(stringResource(R.string.help_guide_send_mail), modifier = Modifier.weight(1f), onClick = { emailGuide(context, connection, os) }, primary = false)
            }
            Spacer(Modifier.height(Gap.Section))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.help_guide_step_count_fmt, index + 1, steps.size),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                LiquidDots(count = steps.size, index = index.coerceIn(0, steps.lastIndex))
            }
            Spacer(Modifier.height(Gap.Card))

            // 단계를 넘기면 앞 카드는 흐려지고 새 카드가 아래에서 살짝 떠오른다(옆으로 미는 움직임은 쓰지 않는다, 나타남 규칙)
            val rise = with(LocalDensity.current) { 8.dp.roundToPx() }
            AnimatedContent(
                targetState = index.coerceIn(0, steps.lastIndex),
                transitionSpec = {
                    (slideInVertically(tween(LiquidMotion.APPEAR_MS, easing = LiquidMotion.Appear)) { rise } + fadeIn(tween(LiquidMotion.FADE_IN_MS, easing = LiquidMotion.Ease))) togetherWith
                        fadeOut(tween(LiquidMotion.FADE_OUT_MS, easing = LiquidMotion.Ease))
                },
                label = "step"
            ) { i ->
                StepCard(steps[i], onCopy = copy, onOpenDev = { openDeveloperOptions(context) }, onOpenLink = { openLink(context, it) })
            }

            Spacer(Modifier.height(Gap.Card))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { index-- }, enabled = index > 0) { Text(stringResource(R.string.help_guide_prev)) }
                if (index < steps.lastIndex) {
                    LiquidButton(stringResource(R.string.help_guide_next), onClick = { index++ }, burst = false)
                } else {
                    Text(
                        stringResource(R.string.help_guide_auto_check),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }

            Spacer(Modifier.height(Gap.Section))
            TroubleCard(GrantGuideContent.troubles(connection, os), onCopy = copy)
        }
    }
}

/** 안 될 때: 자주 나오는 오류를 접어 두고, 누르면 해결 방법과 명령이 펼쳐진다. */
@Composable
private fun TroubleCard(items: List<GrantGuideContent.Trouble>, onCopy: (String) -> Unit) {
    val c = LocalLiquid.current
    var open by remember { mutableStateOf<String?>(null) }
    GlassCard {
        CardTitle(stringResource(R.string.help_guide_troubles_title))
        Text(stringResource(R.string.help_guide_troubles_body), color = c.muted, style = MaterialTheme.typography.bodySmall)
        items.forEachIndexed { i, tr ->
            Spacer(Modifier.height(Gap.Item))
            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.line.copy(alpha = 0.6f)))
            val expanded = open == tr.title
            val rot by animateFloatAsState(if (expanded) 180f else 0f, label = "chev")
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(SmoothShape(Radius.Row))
                    .clickable { open = if (expanded) null else tr.title }
                    .padding(vertical = Gap.RowPad),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr.title, color = c.ink, fontWeight = FontWeight.Medium)
                    tr.error?.let {
                        Text(it, color = c.muted, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace))
                    }
                }
                Icon(Icons.Outlined.KeyboardArrowDown, null, tint = c.muted, modifier = Modifier.graphicsLayer { rotationZ = rot })
            }
            LiquidExpand(expanded) {
                Column(Modifier.padding(bottom = Gap.Item)) {
                    Text(tr.body, color = c.ink, style = MaterialTheme.typography.bodySmall)
                    tr.commands.forEach { cmd ->
                        Spacer(Modifier.height(Gap.Item))
                        CommandBox(cmd, onCopy = { onCopy(cmd) })
                    }
                }
            }
        }
    }
}

@Composable
private fun StepCard(
    step: GrantGuideContent.Step,
    onCopy: (String) -> Unit,
    onOpenDev: () -> Unit,
    onOpenLink: (String) -> Unit
) {
    GlassCard {
        Column {
            // 단계를 넘기면 장면이 부드럽게 바뀐다.
            Crossfade(step.scene, label = "scene") { GuideSceneArt(it) }
            Spacer(Modifier.height(Gap.Item))
            Text(step.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(step.body, style = MaterialTheme.typography.bodyMedium)
            step.links.forEach { (name, url) ->
                Spacer(Modifier.height(Gap.Item))
                Text(name, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(Gap.Item))
                CommandBox(url, onCopy = { onCopy(url) }, extra = { TextButton(onClick = { onOpenLink(url) }) { Text(stringResource(R.string.help_guide_open_link)) } })
            }
            step.commands.forEach { cmd ->
                Spacer(Modifier.height(Gap.Item))
                CommandBox(cmd, onCopy = { onCopy(cmd) })
            }
            if (step.openDevOptions) {
                Spacer(Modifier.height(Gap.Item))
                LiquidButton(stringResource(R.string.help_guide_open_dev), modifier = Modifier.fillMaxWidth(), onClick = onOpenDev, primary = false)
            }
        }
    }
}

/** 선택 항목 위의 작은 제목. */
@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Choice(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Spacer(Modifier.height(Gap.Item))
    LiquidChips(options, selected, label, onSelect)
}

private fun shareGuide(context: Context, c: GrantGuideContent.Connection, os: GrantGuideContent.PcOs) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, Copy.text(R.string.help_grant_subject_fmt, DeveloperProfile.PRODUCT))
        putExtra(Intent.EXTRA_TEXT, GrantGuideContent.fullText(c, os, DeveloperProfile.PRODUCT))
    }
    context.startActivity(Intent.createChooser(send, Copy.text(R.string.help_guide_share_chooser)).withoutGoat(context))
}

private fun emailGuide(context: Context, c: GrantGuideContent.Connection, os: GrantGuideContent.PcOs) {
    val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
        putExtra(Intent.EXTRA_SUBJECT, Copy.text(R.string.help_grant_subject_fmt, DeveloperProfile.PRODUCT))
        putExtra(Intent.EXTRA_TEXT, GrantGuideContent.fullText(c, os, DeveloperProfile.PRODUCT))
    }
    try {
        context.startActivity(mail)
    } catch (e: ActivityNotFoundException) {
        shareGuide(context, c, os)
    }
}

private fun openLink(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        // 브라우저가 없으면 아무것도 하지 않는다(복사 버튼으로 대신).
    }
}

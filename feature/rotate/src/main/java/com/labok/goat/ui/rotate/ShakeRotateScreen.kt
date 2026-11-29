package com.labok.goat.ui.rotate

import com.labok.goat.ui.liquid.LiquidMotion
import com.labok.goat.ui.liquid.SmoothShape
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.labok.goat.core.R
import com.labok.goat.data.rotate.ShakeHaptics
import com.labok.goat.data.rotate.ShakeRotate
import com.labok.goat.domain.ShakeRotatePolicy
import com.labok.goat.ui.components.ContentMaxWidth
import com.labok.goat.ui.components.Gap
import com.labok.goat.ui.components.HelpTopic
import com.labok.goat.ui.components.Radius
import com.labok.goat.ui.components.SheetColumn
import com.labok.goat.ui.components.Space
import com.labok.goat.ui.components.featurePadding
import com.labok.goat.ui.liquid.GlassCard
import com.labok.goat.ui.liquid.LiquidButton
import com.labok.goat.ui.liquid.LiquidSlider
import com.labok.goat.ui.liquid.LiquidSwitch
import com.labok.goat.ui.liquid.LiquidSwitchRow
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.Text
import com.labok.goat.ui.text.Copy
import kotlinx.coroutines.delay

/**
 * 흔들어서 화면 회전: 켜기 스위치, 민감도, 그림 설명. 회전 잠금은 고급 화면 배율 설정과 같은 시스템 설정 권한을 쓴다.
 * @param onGuide 권한이 없을 때 권한 설정 방법을 연다.
 */
@Composable
fun ShakeRotateScreen(contentPadding: PaddingValues, onGuide: () -> Unit, onCalibrate: () -> Unit) {
    val c = LocalLiquid.current
    val context = LocalContext.current
    var permitted by remember { mutableStateOf(ShakeRotate.canWrite(context)) }
    var on by remember { mutableStateOf(ShakeRotate.enabled(context)) }
    // 자동 맞추기 시트에서 바꾼 값도 바로 보이도록 공용 상태를 따른다
    val version by ShakeRotate.changed.collectAsStateWithLifecycle()
    var level by remember(version) { mutableIntStateOf(ShakeRotate.level(context)) }
    var pace by remember(version) { mutableIntStateOf(ShakeRotate.pace(context)) }
    var turn by remember(version) { mutableIntStateOf(ShakeRotate.turn(context)) }
    var swings by remember(version) { mutableIntStateOf(ShakeRotate.swings(context)) }
    var taps by remember(version) { mutableStateOf(ShakeRotate.rejectTaps(context)) }
    var largeOnly by remember(version) { mutableStateOf(ShakeRotate.largeOnly(context)) }
    var advanced by remember { mutableStateOf(false) }
    // 고급 설정은 맨 아래 카드라 펼친 조절바가 내비게이션 막대 밑으로 숨었다(QA 1차). 펼침이 끝날 무렵 목록 끝까지 굴린다.
    // 카드만 보이게(bringIntoView) 하면 목록 아래 여백(내비게이션 막대)을 빼지 않아 맨 아래 버튼이 막대 뒤에 남았다(QA 2차)
    val listState = rememberLazyListState()
    LaunchedEffect(advanced) {
        if (advanced) {
            delay(320)
            // 펼침이 아직 자라는 중이면 남은 거리가 모자라 맨 아래 버튼이 막대 뒤에 걸렸다(1.17.6 점검 2차). 마지막 칸 높이가 멈출 때까지 기다린다
            var prev = -1
            for (i in 0 until 40) {
                withFrameNanos { }
                val h = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.size ?: break
                if (h == prev) break
                prev = h
            }
            // 끝까지 남은 거리만큼 부드럽게 굴린다. 예전처럼 큰 오프셋을 주면 한 프레임에 끝으로 튀었다(1.17.5 전수 점검)
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()
            if (last == null || last.index < info.totalItemsCount - 1) listState.animateScrollToItem(info.totalItemsCount - 1)
            val now = listState.layoutInfo
            val end = now.visibleItemsInfo.lastOrNull() ?: return@LaunchedEffect
            val remaining = end.offset + end.size - (now.viewportEndOffset - now.afterContentPadding)
            if (remaining > 0) listState.animateScrollBy(remaining.toFloat(), tween(LiquidMotion.EXPAND_MS, easing = LiquidMotion.Soft))
        }
    }
    var message by remember { mutableStateOf("") }
    var vibration by remember { mutableIntStateOf(ShakeRotate.vibration(context)) }
    var autoOn by remember { mutableStateOf(ShakeRotate.autoRotateOn(context)) }

    // 빠른 설정에서 자동 회전을 켜고 끄는 것을 바로 반영한다
    DisposableEffect(Unit) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            // 흔든 순간 GOAT가 잠깐 켜는 자동 회전에는 안내를 띄우지 않는다
            override fun onChange(selfChange: Boolean) {
                if (!ShakeRotate.turning) autoOn = ShakeRotate.autoRotateOn(context)
            }
        }
        context.contentResolver.registerContentObserver(Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION), false, observer)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }

    fun turnOn() {
        on = ShakeRotate.setEnabled(context, true)
        message = if (on) "" else Copy.text(R.string.rotate_shake_lock_failed)
    }

    // 권한 설정에서 돌아오거나 빠른 설정에서 자동 회전을 켜고 돌아와도 바로 보이게 한다
    LifecycleResumeEffect(Unit) {
        permitted = ShakeRotate.canWrite(context)
        on = ShakeRotate.enabled(context)
        if (on) ShakeRotate.start(context)
        onPauseOrDispose { }
    }

    LazyColumn(
        state = listState,
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = featurePadding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(Gap.Card),
        modifier = Modifier.fillMaxWidth()
    ) {
        item(key = "intro") {
            Box(Modifier.widthIn(max = ContentMaxWidth)) {
                GlassCard {
                    Text(Copy.SHAKE_INTRO_TITLE, fontWeight = FontWeight.SemiBold, color = c.ink)
                    Text(Copy.SHAKE_INTRO_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(Gap.Item))
                    ShakeTurnArt()
                    Spacer(Modifier.height(Gap.Item))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(Copy.FEATURE_SHAKE_ROTATE, fontWeight = FontWeight.SemiBold, color = if (permitted) c.ink else c.muted)
                            Text(
                                if (on) Copy.SHAKE_ON_BODY else Copy.SHAKE_OFF_BODY,
                                color = c.muted,
                                style = MaterialTheme.typography.bodySmall
                            )
                            // 보조 설명도 같은 설명 덩어리: 띄우지 않고 줄 간격으로만 잇는다(Gap 규칙 2)
                            Text(Copy.SHAKE_NOTIFY_NOTE, color = c.muted, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.width(Space.IconText))
                        LiquidSwitch(on, { want ->
                            when {
                                !want -> {
                                    ShakeRotate.setEnabled(context, false)
                                    on = false
                                }
                                else -> turnOn()
                            }
                        }, enabled = permitted, label = Copy.FEATURE_SHAKE_ROTATE)
                    }
                    AnimatedVisibility(message.isNotEmpty()) {
                        Column {
                            Spacer(Modifier.height(Gap.Item))
                            Text(message, color = c.danger, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(Modifier.height(Gap.Item))
                    Text(Copy.SWITCH_KEEP_NOTE, color = c.muted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if (!permitted) {
            item(key = "permission") {
                Box(Modifier.widthIn(max = ContentMaxWidth)) {
                    GlassCard {
                        Text(Copy.STATUS_NEED_SETUP, fontWeight = FontWeight.SemiBold, color = c.ink)
                        Text(Copy.TODO_SETUP_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(Gap.Item))
                        LiquidButton(Copy.MENU_GUIDE, onClick = onGuide, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        // 켠 뒤 자동 회전이 켜져 있으면 스위치 바로 아래에서 알린다(방금 켠 동작의 결과로 읽히게)
        if (on && autoOn && permitted) {
            item(key = "auto") {
                Box(Modifier.widthIn(max = ContentMaxWidth)) {
                    GlassCard(accent = c.ink) {
                        Text(Copy.SHAKE_AUTO_ON_TITLE, fontWeight = FontWeight.SemiBold, color = c.ink)
                        Text(Copy.SHAKE_AUTO_ON_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(Gap.Item))
                        LiquidButton(Copy.SHAKE_AUTO_OFF_BUTTON, onClick = {
                            ShakeRotate.turnOffAutoRotate(context)
                            autoOn = ShakeRotate.autoRotateOn(context)
                        }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        item(key = "sensitivity") {
            Box(Modifier.widthIn(max = ContentMaxWidth)) {
                GlassCard {
                    Text(Copy.SHAKE_SENSITIVITY_TITLE, fontWeight = FontWeight.SemiBold, color = c.ink)
                    Text(Copy.SHAKE_SENSITIVITY_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(Gap.Item))
                    LiquidSlider(
                        value = level,
                        range = ShakeRotatePolicy.MIN_LEVEL..ShakeRotatePolicy.MAX_LEVEL,
                        onValueChange = { level = it },
                        onValueChangeFinished = { ShakeRotate.setLevel(context, level, "슬라이더") },
                        valueText = { "$it" },
                        description = Copy.SHAKE_SENSITIVITY_LABEL
                    )
                    Spacer(Modifier.height(Gap.Item))
                    LiquidButton(Copy.SHAKE_CALIBRATE, primary = false, modifier = Modifier.fillMaxWidth(), onClick = onCalibrate)
                }
            }
        }
        // 돌릴 때: 어떻게 돌릴지 고르는 두 가지(빠른 회전·큰 화면에서만)를 한 카드에 모은다.
        // 큰 화면에서만은 판정 세부값이 아니라 사용자가 고르는 동작이라 고급 설정에서 꺼내 왔다.
        item(key = "behavior") {
            Box(Modifier.widthIn(max = ContentMaxWidth)) {
                GlassCard {
                    var fast by remember { mutableStateOf(ShakeRotate.fastTurn(context)) }
                    // 묶음 이름은 작고 흐리게: 아래 두 항목 제목과 같은 굵기면 무엇이 묶음이고 무엇이 항목인지 헷갈린다
                    Text(Copy.SHAKE_BEHAVIOR_TITLE, color = c.muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(Gap.Item))
                    LiquidSwitchRow(Copy.SHAKE_FAST_TITLE, Copy.SHAKE_FAST_BODY, fast, enabled = true, onChange = {
                        fast = it
                        ShakeRotate.setFastTurn(context, it)
                    })
                    Spacer(Modifier.height(Gap.Section))
                    LiquidSwitchRow(Copy.SHAKE_LARGE_TITLE, Copy.SHAKE_LARGE_BODY, largeOnly, enabled = true, onChange = { on ->
                        largeOnly = on
                        ShakeRotate.setAdvanced(context, largeOnly = on, how = "스위치")
                    })
                }
            }
        }
        item(key = "vibration") {
            Box(Modifier.widthIn(max = ContentMaxWidth)) {
                GlassCard {
                    Text(Copy.SHAKE_VIBRATION_TITLE, fontWeight = FontWeight.SemiBold, color = c.ink)
                    Text(Copy.SHAKE_VIBRATION_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(Gap.Item))
                    // 값이 바뀔 때마다 그 세기로 예시(휙 … 휘힉)를 울린다
                    LiquidSlider(
                        value = vibration,
                        range = 0..ShakeHaptics.MAX_STRENGTH,
                        onValueChange = { v ->
                            if (v != vibration) {
                                vibration = v
                                ShakeHaptics.play(context, ShakeHaptics.SAMPLE, v)
                            }
                        },
                        onValueChangeFinished = { ShakeRotate.setVibration(context, vibration) },
                        valueText = { if (it == 0) Copy.text(R.string.tweaks_value_off) else "$it" },
                        description = Copy.SHAKE_VIBRATION_TITLE
                    )
                }
            }
        }
        // 회전 제안 버튼: 흔들기 회전은 자동 회전을 끈 채 쓰므로 폰을 돌리면 시스템 회전 버튼이 잠깐 뜬다. 켜 두면 흔들기 회전 중에만 숨기고
        // 끄면 원래대로 둔다(11-01 소장님: 바로가기 대신 GOAT 설정으로)
        item(key = "rotateButton") {
            Box(Modifier.widthIn(max = ContentMaxWidth)) {
                GlassCard {
                    var hide by remember { mutableStateOf(ShakeRotate.hideSuggestions(context)) }
                    LiquidSwitchRow(Copy.SHAKE_ROTATE_BUTTON_TITLE, Copy.SHAKE_ROTATE_BUTTON_BODY, hide, enabled = true, onChange = {
                        hide = it
                        ShakeRotate.setHideSuggestions(context, it)
                    })
                }
            }
        }
        item(key = "advanced") {
            Box(Modifier.widthIn(max = ContentMaxWidth)) {
                GlassCard {
                    // 고급 설정(접었다 펴기): 흔들기를 알아보는 세부값(횟수·빠르기·손목 회전·탭 거르기)만 맨 아래에 접어 둔다. 자동 맞추기가 앞의 셋을 함께 맞춘다
                    Row(
                        Modifier.fillMaxWidth().clip(SmoothShape(Radius.Row)).clickable { advanced = !advanced },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(Copy.SHAKE_ADVANCED_TITLE, fontWeight = FontWeight.SemiBold, color = c.ink)
                            Text(Copy.SHAKE_ADVANCED_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                        }
                        val turnArrow by animateFloatAsState(if (advanced) 180f else 0f, label = "chevron")
                        Icon(Icons.Outlined.KeyboardArrowDown, null, tint = c.ink, modifier = Modifier.graphicsLayer { rotationZ = turnArrow })
                    }
                    AnimatedVisibility(advanced, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        Column {
                            Spacer(Modifier.height(Gap.Section))
                            Text(Copy.SHAKE_SWINGS_TITLE, color = c.ink)
                            Text(Copy.SHAKE_SWINGS_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(Gap.Item))
                            LiquidSlider(
                                value = swings,
                                range = 2..4,
                                onValueChange = { swings = it },
                                onValueChangeFinished = { ShakeRotate.setAdvanced(context, swings = swings, how = "슬라이더") },
                                valueText = { Copy.text(R.string.rotate_shake_swings_value_fmt, it) },
                                description = Copy.SHAKE_SWINGS_TITLE
                            )
                            Spacer(Modifier.height(Gap.Section))
                            Text(Copy.SHAKE_PACE_TITLE, color = c.ink)
                            Text(Copy.SHAKE_PACE_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(Gap.Item))
                            LiquidSlider(
                                value = pace,
                                range = 1..ShakeRotatePolicy.MAX_PACE,
                                onValueChange = { pace = it },
                                onValueChangeFinished = { ShakeRotate.setAdvanced(context, pace = pace, how = "슬라이더") },
                                valueText = { "$it" },
                                description = Copy.SHAKE_PACE_TITLE
                            )
                            Spacer(Modifier.height(Gap.Section))
                            Text(Copy.SHAKE_TURN_TITLE, color = c.ink)
                            Text(Copy.SHAKE_TURN_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(Gap.Item))
                            LiquidSlider(
                                value = turn,
                                range = 0..ShakeRotatePolicy.MAX_TURN,
                                onValueChange = { turn = it },
                                onValueChangeFinished = { ShakeRotate.setAdvanced(context, turn = turn, how = "슬라이더") },
                                valueText = { if (it == 0) Copy.text(R.string.tweaks_value_off) else "$it" },
                                description = Copy.SHAKE_TURN_TITLE
                            )
                            Spacer(Modifier.height(Gap.Item))
                            LiquidSwitchRow(Copy.SHAKE_TAPS_TITLE, Copy.SHAKE_TAPS_BODY, taps, enabled = true, onChange = { on ->
                                taps = on
                                ShakeRotate.setAdvanced(context, rejectTaps = on, how = "스위치")
                            })
                            Spacer(Modifier.height(Gap.Section))
                            LiquidButton(Copy.SHAKE_ADVANCED_RESET, primary = false, modifier = Modifier.fillMaxWidth(), onClick = { ShakeRotate.resetAdvanced(context) })
                        }
                    }
                }
            }
        }
    }
}

/** 사용 방법: 무엇을 하는지, 자동 회전, 누워서 볼 때, 다시 세로로, 민감도·자동 맞추기, 배터리·알림, 앱이 방향을 정할 때, 끌 때. */
@Composable
fun ShakeRotateHelpSheet() {
    SheetColumn(title = Copy.MENU_HELP) {
        HelpTopic(
            stringResource(R.string.tweaks_help_what_title),
            stringResource(R.string.rotate_shake_help_what_body)
        ) { ShakeTurnArt() }
        HelpTopic(
            stringResource(R.string.rotate_shake_help_auto_off_title),
            stringResource(R.string.rotate_shake_help_auto_off_body_fmt, Copy.SHAKE_AUTO_OFF_BUTTON)
        )
        HelpTopic(
            stringResource(R.string.rotate_shake_help_lying_title),
            stringResource(R.string.rotate_shake_help_lying_body)
        ) { LyingDownArt() }
        HelpTopic(
            stringResource(R.string.rotate_shake_help_portrait_title),
            stringResource(R.string.rotate_shake_help_portrait_body)
        ) { ShakeTurnArt(toLandscape = false) }
        HelpTopic(
            stringResource(R.string.rotate_shake_help_level_title),
            stringResource(R.string.rotate_shake_help_level_body_fmt, ShakeRotatePolicy.MAX_LEVEL, Copy.SHAKE_CALIBRATE, CALIBRATE_SECONDS)
        )
        HelpTopic(
            stringResource(R.string.rotate_shake_help_battery_title),
            stringResource(R.string.rotate_shake_help_battery_body)
        )
        HelpTopic(
            stringResource(R.string.rotate_shake_help_app_orientation_title),
            stringResource(R.string.rotate_shake_help_app_orientation_body)
        )
        HelpTopic(
            stringResource(R.string.rotate_shake_help_off_title),
            stringResource(R.string.rotate_shake_help_off_body)
        )
    }
}

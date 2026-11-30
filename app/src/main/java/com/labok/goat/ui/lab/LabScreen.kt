package com.labok.goat.ui.lab

import com.labok.goat.data.lab.PunchBand
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import com.labok.goat.ui.liquid.NoticeKind
import com.labok.goat.ui.liquid.LiquidNotice
import com.labok.goat.ui.liquid.LiquidSwitchRow
import com.labok.goat.data.tweaks.Bloat
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.labok.goat.background.GoatService
import com.labok.goat.data.lab.FingerTouchProbe
import com.labok.goat.data.lab.GoatFlexPanel
import com.labok.goat.data.lab.GripProbe
import com.labok.goat.data.lab.withoutGoat
import com.labok.goat.data.lab.TentMode
import com.labok.goat.data.lab.UnfoldLock
import com.labok.goat.data.log.PublicLogFile
import com.labok.goat.ui.components.Gap
import com.labok.goat.ui.components.Space
import com.labok.goat.ui.liquid.LiquidAccordion
import androidx.compose.runtime.saveable.rememberSaveable
import com.labok.goat.ui.liquid.GlassCard
import com.labok.goat.ui.liquid.LiquidButton
import com.labok.goat.ui.liquid.LiquidButtonPair
import com.labok.goat.ui.liquid.LiquidChips
import com.labok.goat.ui.liquid.LiquidProgressButton
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.Text
import com.labok.goat.ui.nav.NewBadge
import com.labok.goat.ui.nav.NewTag
import com.labok.goat.ui.text.Copy
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 실험실 '조사 도구'. 기능을 만들 때 기기 설정과 시스템 함수를 살펴보는 시험 화면이다.
 * 사이드바 메뉴는 lab 빌드에서만 보인다(코드는 공개 빌드에도 들어 있지만 열 수 없다).
 * - 설정 변경 비교: 바꾸기 전·뒤 설정 전체를 비교해 바뀐 키를 파일로 저장·공유한다.
 * - 시스템 함수 탐색: 화면 밀도·배율 관련 시스템 함수 목록을 파일로 만든다(함수를 실행하지는 않는다).
 */
@Composable
internal fun LabScreen(contentPadding: PaddingValues) {
    val c = LocalLiquid.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // 기록은 오래 걸려, 버튼 안에 물이 차오르며 지금 하는 일과 퍼센트를 보여 준다(null이면 쉬는 중)
    var fingerProgress by remember { mutableStateOf<Float?>(null) }
    var fingerStatus by remember { mutableStateOf("") }
    var gripProgress by remember { mutableStateOf<Float?>(null) }
    var gripStatus by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = Space.Edge)
            .padding(top = 4.dp, bottom = 28.dp)
    ) {
        GlassCard {
            Text("조사 도구", fontWeight = FontWeight.SemiBold, color = c.ink)
            Text(
                "아직 시험 중인 기능과, 만들 기능을 위해 기기 반응을 기록하는 도구입니다. 이미 만든 기능의 조사 도구는 정리했습니다(1.59.1).",
                color = c.muted,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(Modifier.height(Gap.Card))
        // UX 레퍼런스(261129): 리퀴드 표준 부품 견본. 펼치면 아래에 부품 카드들이 이어진다
        var ux by rememberSaveable { mutableStateOf(false) }
        GlassCard {
            LiquidAccordion("UX 레퍼런스", open = ux, onToggle = { ux = !ux }, subtitle = "리퀴드 표준 부품 모음입니다. 새 화면은 이 부품으로만 만듭니다.") {}
        }
        if (ux) {
            Spacer(Modifier.height(Gap.Card))
            UxReference()
        }
        Spacer(Modifier.height(Gap.Card))
        UpdateBlockCard()
        Spacer(Modifier.height(Gap.Card))
        PunchBandCard()
        Spacer(Modifier.height(Gap.Card))
        // 지문 센서 터치 조사(11-13 소장님): 인증 없이 센서에 닿기만 해도 시스템이 알아채는지(닿아 있을 때만 자동 회전 검토)
        GlassCard {
            Text("지문 센서 터치 조사", fontWeight = FontWeight.SemiBold, color = c.ink)
            Text(
                "누르면 진동과 함께 ${FingerTouchProbe.SECONDS}초 동안 기록합니다. 그동안 화면은 만지지 말고, 측면 지문 센서(전원 버튼)를 누르지 말고 손가락으로 톡톡 닿았다 떼기와 위아래로 쓸기를 여러 번 해 주세요. 끝나면 다시 진동하고 결과 파일 공유 창이 열립니다.",
                color = c.muted,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(Gap.Item))
            LiquidProgressButton("기록 시작", progress = fingerProgress, status = fingerStatus, modifier = Modifier.fillMaxWidth(), onClick = {
                if (fingerProgress != null) return@LiquidProgressButton
                fingerProgress = 0f
                fingerStatus = "센서를 만져 주세요"
                buzz(context)
                scope.launch {
                    val ticker = launch {
                        repeat(FingerTouchProbe.SECONDS * 10) { i ->
                            delay(100)
                            fingerProgress = (i + 1) / (FingerTouchProbe.SECONDS * 10f)
                        }
                    }
                    val text = withContext(Dispatchers.IO) { FingerTouchProbe.run() }
                    ticker.cancel()
                    buzz(context)
                    fingerStatus = "파일 저장 중"
                    val uri = withContext(Dispatchers.IO) { PublicLogFile.saveNew(context, PublicLogFile.timestampedName("lab-finger"), text) }
                    fingerProgress = null
                    fingerStatus = ""
                    uri?.let { share(context, it) }
                }
            })
        }
        Spacer(Modifier.height(Gap.Card))
        SensorLiveCard()
        Spacer(Modifier.height(Gap.Card))
        // 손 쥠 센서 시험(11-13 소장님): grip_sensor로 측면 손 닿음·쥠을 구분할 수 있는지(닿아 있을 때만 자동 회전 검토)
        GlassCard {
            Text("손 쥠 센서 시험", fontWeight = FontWeight.SemiBold, color = c.ink)
            Text(
                "누르면 진동이 울릴 때마다 다음 단계로 넘어가며 단계마다 ${GripProbe.PHASE_SECONDS}초씩 기록합니다.\n" + GripProbe.PHASES.joinToString("\n") + "\n끝나면 길게 진동하고 결과 파일 공유 창이 열립니다.",
                color = c.muted,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(Gap.Item))
            LiquidProgressButton("시험 시작", progress = gripProgress, status = gripStatus, modifier = Modifier.fillMaxWidth(), onClick = {
                if (gripProgress != null) return@LiquidProgressButton
                gripProgress = 0f
                scope.launch {
                    val text = withContext(Dispatchers.IO) {
                        GripProbe.run(context) { i ->
                            buzz(context)
                            scope.launch {
                                gripStatus = GripProbe.PHASES[i]
                                gripProgress = i / GripProbe.PHASES.size.toFloat()
                            }
                        }
                    }
                    buzz(context, 400)
                    gripStatus = "파일 저장 중"
                    val uri = withContext(Dispatchers.IO) { PublicLogFile.saveNew(context, PublicLogFile.timestampedName("lab-grip"), text) }
                    gripProgress = null
                    gripStatus = ""
                    uri?.let { share(context, it) }
                }
            })
        }
        Spacer(Modifier.height(Gap.Card))
        // 펼침 잠금화면 실험(11-06 소장님): 잠긴 채 펼칠 때 PIN 입력창 대신 시계·배경 잠금화면에 머물게 할 수 있는지 실기에서 비교한다
        GlassCard {
            var unfoldMode by remember { mutableIntStateOf(UnfoldLock.mode(context)) }
            Text("펼침 잠금화면 실험", fontWeight = FontWeight.SemiBold, color = c.ink)
            Text(
                "안 깨움: 접힌 채 화면이 꺼지면 접힘 상태를 닫힘으로 고정해 펼쳐도 화면이 켜지지 않게 하고, 전원 버튼으로 켜면 풉니다. 다시 끔: 펼쳐서 켜지면 바로 다시 끕니다. 입력창 닫기·껐다 켜기: 잠긴 채 펼칠 때 PIN 입력창 대신 잠금화면에 머물게 합니다. 잠금은 풀지 않습니다. 결과는 문제 신고의 앱 로그로 보내 주세요. Shizuku가 필요합니다.",
                color = c.muted,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(Gap.Item))
            LiquidChips(
                options = listOf(UnfoldLock.MODE_OFF, UnfoldLock.MODE_NO_WAKE, UnfoldLock.MODE_STAY_OFF, UnfoldLock.MODE_BACK, UnfoldLock.MODE_SCREEN),
                selected = unfoldMode,
                label = {
                    when (it) {
                        UnfoldLock.MODE_NO_WAKE -> "안 깨움"
                        UnfoldLock.MODE_STAY_OFF -> "다시 끔"
                        UnfoldLock.MODE_BACK -> "입력창 닫기"
                        UnfoldLock.MODE_SCREEN -> "껐다 켜기"
                        else -> "끔"
                    }
                },
                onSelect = {
                    unfoldMode = it
                    UnfoldLock.setMode(context, it)
                    GoatService.sync(context)
                }
            )
            Spacer(Modifier.height(Gap.Item))
            LiquidButton("조사 파일 만들기", primary = false, modifier = Modifier.fillMaxWidth(), onClick = {
                scope.launch {
                    val text = withContext(Dispatchers.IO) { UnfoldLock.diagnose(context) }
                    val uri = withContext(Dispatchers.IO) { PublicLogFile.saveNew(context, PublicLogFile.timestampedName("unfold-lock"), text) }
                    uri?.let { share(context, it) }
                }
            })
        }
    }
}

/** 기록 시작·끝을 손으로 알 수 있게 짧게 울린다(화면을 보지 않고 센서를 만지는 동안). */
private fun buzz(context: Context, ms: Long = 120) {
    runCatching { context.getSystemService(Vibrator::class.java).vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE)) }
}

private fun share(context: Context, uri: Uri) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "실험실 결과 보내기").withoutGoat(context))
}

/**
 * 소프트웨어 업데이트 끄기(실험, 261130 소장 「한번 테스트해봐야」, 디시 11-24 요청): 삼성 업데이트 앱을 기본 앱 정리와 같은
 * 방식(pm disable-user, Shizuku)으로 멈춘다. 지우지 않으므로 스위치로 언제든 되돌린다. 보안 업데이트도 함께 멈추므로 경고를 둔다.
 * 패키지 이름은 기기마다 다를 수 있어, 이름에 update·fota·syncml·soagent가 든 앱 목록도 함께 보여 준다(실기 확인용).
 */
@Composable
private fun UpdateBlockCard() {
    val c = LocalLiquid.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val targets = remember {
        listOf(
            Bloat.App("com.wssyncmldm", "소프트웨어 업데이트", "업데이트", "설정 → 소프트웨어 업데이트가 열리지 않고, 새 펌웨어 알림·자동 내려받기가 멈춥니다."),
            Bloat.App("com.sec.android.soagent", "업데이트 확인 도우미", "업데이트", "새 펌웨어를 주기적으로 확인하는 서비스입니다.")
        )
    }
    var state by remember { mutableStateOf<Map<String, Boolean>?>(null) }
    var related by remember { mutableStateOf<List<String>?>(null) }
    var busy by remember { mutableStateOf(false) }
    fun refresh() = scope.launch {
        val (s, r) = withContext(Dispatchers.IO) { Bloat.scan(targets) to Bloat.find("update", "fota", "syncml", "soagent") }
        state = s
        related = r
    }
    LaunchedEffect(Unit) { refresh() }
    GlassCard {
        Text("소프트웨어 업데이트 끄기(실험)", fontWeight = FontWeight.SemiBold, color = c.ink)
        Text("구형 기기에서 원치 않는 펌웨어 업데이트를 막습니다. 앱을 지우지 않고 멈추기만 하므로 스위치로 언제든 되돌릴 수 있습니다.", color = c.muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(Gap.Item))
        LiquidNotice("보안 업데이트도 함께 멈춥니다. 시험이 끝나면 다시 켜 두세요.", kind = NoticeKind.Danger)
        Spacer(Modifier.height(Gap.Item))
        val s = state
        when {
            s == null -> Text("Shizuku를 연결하면 이 기기의 업데이트 앱을 찾습니다.", color = c.muted, style = MaterialTheme.typography.bodySmall)
            s.isEmpty() -> Text("이 기기에서 알려진 업데이트 앱을 찾지 못했습니다. 아래 관련 앱 목록을 보내 주세요.", color = c.muted, style = MaterialTheme.typography.bodySmall)
            else -> targets.filter { it.pkg in s }.forEachIndexed { i, app ->
                if (i > 0) Spacer(Modifier.height(Gap.Item))
                LiquidSwitchRow(app.name, app.note, checked = s.getValue(app.pkg), enabled = !busy) { off ->
                    busy = true
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { Bloat.set(context, app, off, "실험실 업데이트 끄기") }
                        busy = false
                        Toast.makeText(context, if (ok) (if (off) "${app.name}를 껐습니다." else "${app.name}를 다시 켰습니다.") else "바꾸지 못했습니다. 기록을 확인해 주세요.", Toast.LENGTH_SHORT).show()
                        refresh()
                    }
                }
            }
        }
        related?.takeIf { it.isNotEmpty() }?.let { list ->
            Spacer(Modifier.height(Gap.Item))
            Text("이름에 update·fota가 든 앱: " + list.joinToString(", "), color = c.muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/**
 * 펀치홀 띠 색(실험, 11-28 김동우님 메일 · 261130 소장 「실험실에 남겨」): 삼성 「카메라 영역 감추기」가 검게 칠하는 위쪽 띠를
 * 고른 색으로 덮는다. 띠(빈 카메라 영역)의 터치만 받는 일반 오버레이다. 실기에서 띠 위에 그려지는지 확인한다.
 */
@Composable
private fun PunchBandCard() {
    val c = LocalLiquid.current
    val context = LocalContext.current
    var color by remember { mutableIntStateOf(PunchBand.color(context)) }
    GlassCard {
        Text("펀치홀 띠 색(실험)", fontWeight = FontWeight.SemiBold, color = c.ink)
        Text("「카메라 영역 감추기」를 켜면 카메라 쪽 띠가 검게 칠해집니다. 그 띠를 고른 색으로 덮어 밝은 화면의 웹소설·웹툰과 어울리게 합니다. 「다른 앱 위에 표시」 권한이 필요합니다.", color = c.muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(Gap.Item))
        LiquidChips(
            options = PunchBand.COLORS,
            selected = color,
            label = { listOf("끔", "흰색", "종이색", "회색")[PunchBand.COLORS.indexOf(it)] },
            onSelect = {
                if (PunchBand.set(context, it)) color = it
                else context.startActivity(android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:" + context.packageName)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        )
        Spacer(Modifier.height(Gap.Item))
        Text("띠를 덮으려면 설정 → 디스플레이 → 카메라 컷아웃(카메라 영역 감추기) 앱 목록에서 GOAT를 「전체 화면」으로 두세요. 그러지 않으면 삼성이 GOAT도 띠 밖으로 밀어냅니다.", color = c.muted, style = MaterialTheme.typography.labelSmall)
        val band = remember(color) { PunchBand.band(context) }
        Text(
            band?.let { (edge, px) -> "지금 띠: " + when (edge) { android.view.Gravity.TOP -> "위"; android.view.Gravity.BOTTOM -> "아래"; android.view.Gravity.LEFT -> "왼쪽"; else -> "오른쪽" } + " ${px}px" } ?: "지금 화면에는 카메라 영역이 없습니다.",
            color = c.muted, style = MaterialTheme.typography.labelSmall
        )
    }
}

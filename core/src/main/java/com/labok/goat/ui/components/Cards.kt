package com.labok.goat.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.labok.goat.data.shell.GoatConnect
import com.labok.goat.core.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.os.Build
import android.content.pm.PackageManager
import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.labok.goat.data.shizuku.ShizukuAccess
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.labok.goat.ui.liquid.GlassCard
import com.labok.goat.ui.liquid.LiquidButton
import com.labok.goat.ui.liquid.LiquidShape
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.SmoothShape
import com.labok.goat.ui.liquid.Text
import com.labok.goat.ui.text.Copy

/*
 * 화면마다 따로 그리던 카드·대화창을 하나로 모은 표준(261129 UX 레퍼런스화, 실험실 UX 레퍼런스에 견본).
 */

/** 할 일 카드의 내용(제목·설명·주 단추). 한 카드에 할 일이 둘 이상이면 이것을 차례로 놓는다(사이 간격 Gap.Section). */
@Composable
fun ActionContent(title: String, body: String, button: String, onClick: () -> Unit) {
    val c = LocalLiquid.current
    CardTitle(title)
    Text(body, color = c.muted, style = MaterialTheme.typography.bodySmall)
    Spacer(Modifier.height(Gap.Item))
    LiquidButton(button, onClick = onClick, modifier = Modifier.fillMaxWidth())
}

/** 권한 준비 할 일 내용(시스템 설정 권한 안내 열기). */
@Composable
fun NeedSetupContent(onGuide: () -> Unit) = ActionContent(Copy.STATUS_NEED_SETUP, Copy.TODO_SETUP_BODY, Copy.MENU_GUIDE, onGuide)

/** Shizuku가 연결되지 않아 기능을 쓸 수 없을 때(기능 화면 7곳 공통). */
@Composable
fun NeedShizukuCard(onConnect: () -> Unit, modifier: Modifier = Modifier) = GlassCard(modifier) { NeedShizukuContent(onConnect) }

/** [NeedShizukuCard]의 내용. 카드 안에 다른 안내를 더 붙이는 화면(촬영음의 PC 명령 등)이 쓴다. */
@Composable
fun NeedShizukuContent(onConnect: () -> Unit) {
    val c = LocalLiquid.current
    CardTitle(Copy.NEED_SHIZUKU_TITLE)
    Text(Copy.NEED_SHIZUKU_BODY, color = c.muted, style = MaterialTheme.typography.bodySmall)
    Spacer(Modifier.height(Gap.Item))
    ConnectButtons(onShizuku = onConnect)
}

/**
 * 연결 단추 한 쌍: 「Shizuku 없이 연결」(GOAT 자체 연결)과 「Shizuku 연결하기」. Shizuku를 설치하지 않은 사람에게는
 * 다른 앱 없이 되는 GOAT 연결을 주 단추로, 이미 Shizuku를 쓰는 사람에게는 Shizuku를 주 단추로 둔다.
 */
@Composable
fun ConnectButtons(onShizuku: () -> Unit, onStart: () -> Unit = {}) {
    val shizuku by ShizukuAccess.status.collectAsState()
    val hasShizuku = shizuku != ShizukuAccess.State.NOT_INSTALLED
    Column(verticalArrangement = Arrangement.spacedBy(Gap.Item)) {
        if (hasShizuku) {
            LiquidButton(Copy.SHIZUKU_CONNECT, modifier = Modifier.fillMaxWidth(), onClick = { onStart(); onShizuku() })
            ConnectWithoutShizukuButton(onStart = onStart)
        } else {
            ConnectWithoutShizukuButton(onStart = onStart, primary = true)
            LiquidButton(Copy.SHIZUKU_CONNECT, modifier = Modifier.fillMaxWidth(), primary = false, onClick = { onStart(); onShizuku() })
        }
    }
}

/**
 * 「Shizuku 없이 연결」: Shizuku 앱 없이 GOAT가 무선 디버깅으로 스스로 셸 권한을 얻는 길.
 * 알림 권한이 있어야 페어링 코드를 받으므로 먼저 묻는다. Shizuku 연결 단추 아래 보조 단추로 둔다.
 */
@Composable
fun ConnectWithoutShizukuButton(onStart: () -> Unit = {}, primary: Boolean = false) {
    val context = LocalContext.current
    // 알림 권한 창이 닫힌 뒤에 시작하고 나서야 [onStart](대화창 닫기 등)를 부른다. 먼저 닫으면 결과 콜백을 받을 화면이 사라진다
    val notify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { GoatConnect.begin(context); onStart() }
    LiquidButton(stringResource(R.string.goat_connect_without_shizuku), primary = primary, modifier = Modifier.fillMaxWidth(), onClick = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notify.launch(Manifest.permission.POST_NOTIFICATIONS) else { GoatConnect.begin(context); onStart() }
    })
}

/** 시스템 설정 권한이 없어 준비가 필요할 때(기능 화면 6곳 공통). */
@Composable
fun NeedSetupCard(onGuide: () -> Unit, modifier: Modifier = Modifier) = GlassCard(modifier) { NeedSetupContent(onGuide) }

/**
 * 확인 대화창(원본 웹 UI danger_confirm의 가벼운 판): 제목·설명 아래 [취소] [확인] 리퀴드 단추.
 * 되돌리기 어려운 동작이면 [danger]로 확인 단추를 빨간색으로. 모서리는 카드 반경(초타원). 확인은 한 번만 받는다.
 */
@Composable
fun LiquidConfirmDialog(
    title: String,
    body: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
    cancel: String = Copy.CANCEL
) {
    val c = LocalLiquid.current
    // 확인을 한 번 누르면 창이 닫힐 때까지 다시 받지 않는다(빠른 두 번 누름에 동작이 두 번 나가지 않게, 원본 웹 UI danger_confirm busy)
    var sent by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = SmoothShape(LiquidShape.card),
        containerColor = c.surface,
        title = { Text(title, color = c.ink, fontWeight = FontWeight.SemiBold) },
        text = { Text(body, color = c.muted) },
        confirmButton = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Between)) {
                LiquidButton(cancel, onClick = onDismiss, primary = false, modifier = Modifier.weight(1f))
                LiquidButton(confirm, onClick = { if (!sent) { sent = true; onConfirm() } }, danger = danger, modifier = Modifier.weight(1f))
            }
        }
    )
}

/** 목록이 비었을 때 목록 자리의 한 줄(작은 빈 상태). 카드 하나를 채울 때는 [com.labok.goat.ui.liquid.LiquidEmptyState]. */
@Composable
fun EmptyLine(text: String, modifier: Modifier = Modifier) {
    val c = LocalLiquid.current
    Text(text, color = c.muted, style = MaterialTheme.typography.bodySmall, modifier = modifier)
}

/**
 * 카드·묶음 제목(굵은 잉크색 한 줄). 화면 읽기(TalkBack)에 「제목」으로 알려 제목 단위로 건너뛰며 훑을 수 있게 한다
 * (WCAG 1.3.1, 예전에는 제목 표시가 한 곳도 없었다, 261211 접근성 점검).
 */
@Composable
fun CardTitle(text: String) {
    Text(text, fontWeight = FontWeight.SemiBold, color = LocalLiquid.current.ink, modifier = Modifier.semantics { heading() })
}

/**
 * 기능을 켜려는 순간 연결을 묻는 창. 화면에 들어오자마자 연결 카드를 들이밀지 않고,
 * 스위치를 누를 때 이유와 함께 묻는다(Android 「맥락 속에서 권한 요청」·NN/g 권한 요청). [Shizuku로 연결]·[Shizuku 없이 연결]·[나중에].
 */
@Composable
fun ConnectFirstDialog(onConnect: () -> Unit, onDismiss: () -> Unit) {
    val c = LocalLiquid.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = SmoothShape(LiquidShape.card),
        containerColor = c.surface,
        title = { Text(stringResource(R.string.connect_first_title), color = c.ink, fontWeight = FontWeight.SemiBold) },
        text = { Text(stringResource(R.string.connect_first_body), color = c.muted) },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Gap.Item)) {
                ConnectButtons(onShizuku = onConnect, onStart = onDismiss)
                LiquidButton(stringResource(R.string.later), primary = false, modifier = Modifier.fillMaxWidth(), onClick = onDismiss)
            }
        }
    )
}

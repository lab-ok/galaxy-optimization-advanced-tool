package com.labok.goat.ui.about

import com.labok.goat.ui.components.CardTitle
import com.labok.goat.ui.liquid.LiquidExpand
import com.labok.goat.ui.liquid.ExpandChevron
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import com.labok.goat.ui.components.Gap
import com.labok.goat.ui.components.SheetColumn
import com.labok.goat.ui.components.Space
import com.labok.goat.ui.liquid.GlassCard
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.Text
import com.labok.goat.ui.text.Copy
import kotlinx.coroutines.delay

/** 변경 기록 한 판. [sections]는 (묶음 이름, 바뀐 점들). */
internal data class Release(
    val version: String,
    val date: String,
    val summary: String,
    val sections: List<Pair<String, List<String>>>,
    /** 영어판. 없으면 한국어를 보인다. */
    val en: En? = null
)

/** 변경 기록 한 판의 영어 문구. 묶음 이름은 Added·Changed·Fixed. */
internal data class En(val summary: String, val sections: List<Pair<String, List<String>>>)

/** 판마다 바뀐 점. 새 판은 맨 앞에 더한다. */
internal val CHANGELOG = listOf(
    Release(
        "GOAT 1.62.1",
        "2026-12-26",
        "상단바를 숨긴 동안 앱이 열리면서 스스로 띄우는 키보드가 막히지 않게 했습니다(시험 버전).",
        listOf("고침" to listOf(
            "검색 앱처럼 열리자마자 키보드를 띄우는 앱에서, 상단바 숨기기를 켜 두면 키보드가 뜨지 않는 때가 있었습니다. 새 화면이 열릴 때 입력란이 이미 선택되어 있으면 GOAT가 자리를 비켜 키보드가 뜨게 합니다. 키보드가 뜨지 않으면 다시 숨기며, 그동안 상단바가 잠깐 보일 수 있습니다."
        )),
        en = En(
            "Apps that open the keyboard by themselves can now do so while the status bar is hidden (test version).",
            listOf("Fixed" to listOf(
            "With Hide status bar on, apps that show the keyboard as soon as they open, such as search apps, sometimes could not. When a screen opens with a text field already selected, GOAT now steps aside so the keyboard can appear. If it does not, GOAT hides the status bar again, so the bar may show briefly."
        ))
        )
    ),
    Release(
        "GOAT 1.62.0",
        "2026-12-26",
        "화면 움직임을 매끄럽게 다듬고, 상단바 숨기기 중 키보드와 절전 모드 주사율 문제를 고쳤습니다.",
        listOf("변경" to listOf(
            "화면 전환, 시트, 메뉴가 저사양 폰에서도 덜 끊깁니다. 홈으로 돌아올 때 보던 위치가 그대로 남고, 설명 그림과 염소 로고는 몇 초만 움직이고 멈춰 배터리를 덜 씁니다.",
            "「Shizuku 없이 연결」이 지금 할 일을 한 단계씩 알림으로 안내합니다. 앱 전체의 연결 안내도 Shizuku와 GOAT 연결 모두에 맞게 고쳤습니다.",
            "Android 17에서는 「절전 모드에서도 120Hz」를 숨기고 이유를 안내합니다. 설정이 적용되어 있어도 60Hz로 유지된다는 신고가 여러 기기에서 있었습니다. GOAT로 켜 둔 적이 있으면 끌 수 있도록 계속 보입니다.",
            "폴드 도움말에, 두 화면의 DPI가 다르면 접고 펼 때 일부 앱이 새로고침되거나 다시 시작될 수 있다는 안내를 더했습니다.",
            "저장소 이름이 galaxy-goat로 바뀌어 앱 안의 링크와 업데이트 주소를 새 주소로 바꿨습니다."
        ), "고침" to listOf(
            "상단바를 숨긴 동안 입력란을 눌러도 키보드가 뜨지 않는 때가 있던 문제를 고쳤습니다.",
            "절전 모드에서 「주사율 고정」 메뉴가 사라지거나 고르기가 거절되던 문제를 고쳤습니다.",
            "「절전 모드에서도 120Hz」를 끄면 다시 켜지던 문제를 고쳤습니다. GOAT로 켜지 않은 항목을 끄려 하면 이유를 알려 줍니다.",
            "절전 중 「백그라운드 네트워크 허용」을 시스템이 계속 되돌리는 기기에서 끝없이 다시 켜던 것을 멈추고 화면에 알립니다.",
            "클립보드 공유가 방금 복사한 글 대신 예전 내용을 공유하던 문제와, 타일을 처음 누르면 반응이 없던 문제를 고쳤습니다."
        )),
        en = En(
            "Smoother motion across the app, plus fixes for the keyboard while the status bar is hidden and for refresh rate options in Power saving.",
            listOf("Changed" to listOf(
            "Screen transitions, sheets and menus are smoother, including on low-end phones. Home keeps its scroll position, and illustrations and the goat logo settle after a few seconds to save battery.",
            "Connect without Shizuku now guides you one step at a time with notifications, and connection guidance across the app covers both Shizuku and the GOAT connection.",
            "On Android 17, Keep 120 Hz in Power saving is hidden and the screen explains why. Several phones were reported to stay at 60 Hz even with the setting applied. If you turned it on with GOAT, it stays visible so you can turn it off.",
            "Fold help now notes that some apps may reload or restart when you fold or unfold if the two screens use different DPI.",
            "The repository is now named galaxy-goat, so links and the update address in the app point to the new address."
        ), "Fixed" to listOf(
            "Tapping a text field sometimes did not open the keyboard while the status bar was hidden.",
            "In Power saving, the refresh rate menu could disappear or refuse to change anything.",
            "Keep 120 Hz in Power saving turned itself back on after you turned it off. If GOAT did not turn an option on, it now tells you why it was left on.",
            "On phones that keep resetting Allow background network, GOAT now stops re-applying it and tells you on the screen.",
            "Clipboard Share could share older content instead of the text you just copied, and the first tap on its tile could do nothing."
        ))
        )
    ),
    Release(
        "GOAT 1.61.7",
        "2026-12-26",
        "상단바를 숨긴 동안 입력란을 눌러도 키보드가 뜨지 않던 문제를 고쳤습니다(시험 버전).",
        listOf("고침" to listOf(
            "상단바 숨기기를 켜 두면 입력란을 눌러도 키보드가 뜨지 않는 때가 있었습니다. GOAT가 누름을 늦게 알아챈 경우에도 입력란을 한 번 더 눌러 키보드를 띄웁니다.",
            "앱이 누른 곳을 알려 주지 않아도, 초점을 가진 입력란이 있으면 찾아서 키보드를 띄웁니다."
        )),
        en = En(
            "Tapping a text field now opens the keyboard more reliably while the status bar is hidden (test version).",
            listOf("Fixed" to listOf(
            "With Hide status bar on, tapping a text field sometimes did not open the keyboard. GOAT now taps the field once more even when it notices the tap late.",
            "If an app does not report where you tapped, GOAT now looks for the focused text field and opens the keyboard for it."
        ))
        )
    ),
    Release(
        "GOAT 1.61.6",
        "2026-12-25",
        "절전 모드에서 주사율 메뉴가 사라지던 문제를 고쳤습니다(시험 버전).",
        listOf("고침" to listOf(
            "절전 모드 중에는 화면이 60Hz만 알려 주어, 120Hz 기기인데도 「주사율 고정」 메뉴가 사라지는 일이 있었습니다. 이제 메뉴를 그대로 두고, 최고 주사율을 아직 모르면 절전 모드를 끄고 한 번 열어 달라고 안내합니다.",
            "「백그라운드 네트워크 허용」을 시스템이 계속 되돌리는 기기에서 GOAT가 끝없이 다시 켜던 것을 고쳤습니다. 10분 안에 3번 되돌려지면 자동 유지를 멈추고 화면에 알립니다.",
            "절전 모드 다듬기에서 GOAT로 켜지 않은 항목을 끄려 하면 아무 반응이 없던 것을, 끄지 않은 이유를 알려 주도록 고쳤습니다."
        ), "변경" to listOf(
            "Android 17에서는 「절전 모드에서도 120Hz」를 숨기고 이유를 안내합니다. 설정이 이미 적용되어 있어도 60Hz로 유지된다는 신고가 여러 기기에서 있었습니다. GOAT로 켜 둔 적이 있으면 끌 수 있도록 계속 보입니다.",
            "폴드 도움말에, 두 화면의 DPI가 다르면 접고 펼 때 일부 앱이 새로고침되거나 다시 시작될 수 있다는 안내를 더했습니다.",
            "저장소 이름이 galaxy-goat로 바뀌어 앱 안의 링크와 업데이트 주소를 새 주소로 바꿨습니다."
        )),
        en = En(
            "The refresh rate menu no longer disappears in Power saving (test version).",
            listOf("Fixed" to listOf(
            "In Power saving the screen reports only 60 Hz, so the refresh rate menu could disappear on 120 Hz phones. The menu now stays, and if the top rate is not known yet, GOAT asks you to turn Power saving off and open the screen once.",
            "On phones where the system keeps resetting Allow background network, GOAT kept re-applying it endlessly. After three resets within 10 minutes it now stops and tells you on the screen.",
            "In Power Saving Tune-up, trying to turn off an option GOAT did not turn on did nothing. GOAT now tells you why it was left on."
        ), "Changed" to listOf(
            "On Android 17, Keep 120 Hz in Power saving is hidden and the screen explains why. Several phones were reported to stay at 60 Hz even with the setting applied. If you turned it on with GOAT, it stays visible so you can turn it off.",
            "Fold help now notes that some apps may reload or restart when you fold or unfold if the two screens use different DPI.",
            "The repository is now named galaxy-goat, so links and the update address in the app point to the new address."
        ))
        )
    ),
    Release(
        "GOAT 1.61.5",
        "2026-12-17",
        "절전 모드에서도 120Hz를 끄면 다시 켜지던 문제를 고쳤습니다(시험 버전).",
        listOf("고침" to listOf(
            "「절전 모드에서도 120Hz」를 끄면 「변경하지 못했습니다」가 뜨고 다시 켜지는 기기가 있었습니다. 끌 때 설정값 확인이 실패로 판정되면, 켜 둔 설정을 유지하는 기능이 그 항목을 다시 걸었습니다. 이제 끄면 유지 기능부터 해제하고, 120Hz 값이 아니면 꺼진 것으로 봅니다.",
            "절전 모드 중에는 화면이 60Hz만 알려 주어 주사율 고정이 「최고 60Hz」로 거절됐습니다. 이제 평소에 본 최고 주사율을 기억해 씁니다.",
            "「절전 모드에서도 120Hz」 설명에, 기기나 소프트웨어 버전에 따라 이 설정이 듣지 않아 60Hz로 남을 수 있다는 안내를 더했습니다."
        )),
        en = En(
            "Turning off Keep 120 Hz in Power saving no longer turns it back on (test version).",
            listOf("Fixed" to listOf(
            "On some phones, turning off Keep 120 Hz in Power saving showed “Couldn't change” and the option turned itself back on. When the check after turning it off failed, the keep-on feature re-applied it. Turning it off now stops the keep-on feature first, and any value other than the 120 Hz one counts as off.",
            "In Power saving the screen reports only 60 Hz, so Refresh rate lock refused to change anything. GOAT now remembers the highest rate it has seen and uses that.",
            "The Keep 120 Hz in Power saving description now says that some phones and software versions ignore the setting and stay at 60 Hz."
        ))
        )
    ),
    Release(
        "GOAT 1.61.4",
        "2026-12-14",
        "화면 전환과 움직임을 다듬어 저사양 폰에서도 덜 끊기게 했습니다(시험 버전).",
        listOf("변경" to listOf(
            "기능 화면으로 갈 때 이전 화면은 흐려지며 사라지고, 새 화면은 아래에서 살짝 떠오릅니다. 화면 전체를 물방울로 자르며 번지던 전환보다 프레임마다 할 일이 적습니다.",
            "홈으로 돌아올 때 카드를 처음부터 다시 그리지 않아 멈칫하지 않고, 보던 스크롤 위치도 그대로 남습니다.",
            "설명 그림과 염소 로고는 화면에 들어온 뒤 몇 초만 움직이고 멈춥니다. 가만히 보고 있을 때 화면을 계속 다시 그리지 않아 배터리를 덜 쓰고 스크롤과 누름이 덜 끊깁니다. 화면을 다시 열거나 염소를 누르면 다시 움직입니다.",
            "시트와 메뉴를 열고 닫을 때 뒤 화면이 흐려지는 동안 앱 전체를 다시 그리던 것을 고쳐, 시트가 더 매끄럽게 열리고 닫힙니다.",
            "펼침, 나타남, 단계 넘김의 움직임을 앱 전체에서 같은 시간과 곡선으로 맞추고, 권한 안내 단계 사이 간격을 다른 화면과 같게 맞췄습니다."
        )),
        en = En(
            "Screen transitions and motion are smoother, including on low-end phones (test version).",
            listOf("Changed" to listOf(
            "Opening a feature screen now fades out the previous screen while the new one rises gently into place. This does less work per frame than the old full-screen blob reveal.",
            "Going back to Home no longer rebuilds every card, so there is no hitch, and the scroll position is kept.",
            "Illustrations and the goat logo move for a few seconds after they appear, then settle. The screen no longer redraws while you are just looking at it, which saves battery and keeps scrolling and taps smooth. Reopening the screen or tapping the goat starts them again.",
            "Sheets and menus no longer redraw the whole app while the screen behind them blurs, so they open and close more smoothly.",
            "Expand, appear and step-change animations now share the same timing and curves across the app, and the spacing between permission-guide steps matches other screens."
        ))
        )
    ),
    Release(
        "GOAT 1.61.3",
        "2026-12-14",
        "Shizuku 없이 연결을 단계 안내 방식으로 바꾸고, 앱 전체의 연결 안내에 GOAT 연결을 넣었습니다(시험 버전).",
        listOf("변경" to listOf(
            "Shizuku 없이 연결: GOAT가 Wi-Fi, 개발자 옵션, 무선 디버깅, 페어링 코드 순서로 지금 할 일 한 가지만 알림으로 알리고, 알림을 누르면 그 설정 화면을 곧바로 엽니다. 단계를 마치면 GOAT가 알아차리고 다음 단계로 넘어갑니다. 시스템 설정 권한이 이미 있으면 무선 디버깅은 GOAT가 직접 켭니다.",
            "권한 설정 안내에 「Shizuku 없이」 방법을 추가했습니다. Shizuku를 설치하지 않은 기기에서는 이 방법이 기본으로 선택되고, 기능 화면의 연결 단추도 「Shizuku 없이 연결」이 먼저 나옵니다.",
            "홈, 기능 화면, 도움말, 권한 설명, 연결 끊김 알림의 안내를 Shizuku나 GOAT 연결 모두에 맞게 고쳤습니다. GOAT 연결로 쓰는 기기에서 연결이 끊기면 알림을 눌러 GOAT가 다시 연결합니다."
        )),
        en = En(
            "Connect without Shizuku now guides you step by step, and connection guidance across the app includes the GOAT connection (test version).",
            listOf("Changed" to listOf(
            "Connect without Shizuku: GOAT walks through Wi-Fi, Developer options, Wireless debugging and the pairing code, showing only the current step in a notification. Tapping the notification opens the matching Settings screen, and GOAT moves on by itself when a step is done. If GOAT already has the system settings permission, it turns on Wireless debugging itself.",
            "Permission setup has a new No Shizuku method. It is selected by default when Shizuku isn't installed, and feature screens show Connect without Shizuku first.",
            "Guidance on Home, feature screens, help, permission descriptions and the disconnection notification now covers both Shizuku and the GOAT connection. On devices using the GOAT connection, tapping the disconnection notification makes GOAT reconnect."
        ))
        )
    ),
    Release(
        "GOAT 1.61.2",
        "2026-12-14",
        "클립보드 공유 타일을 처음 누를 때 아무 반응이 없던 문제를 보강했습니다(시험 버전).",
        listOf("고침" to listOf(
            "빠른 설정의 클립보드 공유 타일을 처음 누르면 공유 창이 뜨지 않는 경우가 있었습니다. GOAT가 백그라운드에 있을 때도 타일에서 화면을 열 수 있도록 허용했습니다. 진단 기록에는 타일 누름을 받았는지와 화면이 열렸는지를 남깁니다."
        )),
        en = En(
            "Tapping the Clipboard Share tile for the first time no longer does nothing (test version).",
            listOf("Fixed" to listOf(
            "The first tap on the Clipboard Share Quick Settings tile sometimes did not open the share sheet. GOAT now allows the tile to open its screen while GOAT is in the background. The diagnostic log records whether the tap was received and whether the screen opened."
        ))
        )
    ),
    Release(
        "GOAT 1.61.1",
        "2026-12-13",
        "클립보드 공유가 첫 시도에 예전 클립보드 내용을 공유하던 문제를 고쳤습니다(시험 버전).",
        listOf("고침" to listOf(
            "클립보드 공유를 열자마자 클립보드를 읽으면, 일부 기기에서 방금 복사한 글 대신 그 전 내용을 공유했습니다. 이제 화면이 뜬 뒤 잠깐 기다렸다가 가장 최근 내용을 읽습니다. 진단 기록에는 읽은 글자 수와 복사된 지 몇 초인지만 남깁니다."
        )),
        en = En(
            "Clipboard Share no longer shares older clipboard content on the first try (test version).",
            listOf("Fixed" to listOf(
            "Reading the clipboard the moment Clipboard Share opened could return the previous item instead of the text just copied on some devices. GOAT now waits briefly and reads the latest content. The diagnostic log records only the character count and how long ago it was copied."
        ))
        )
    ),
    Release(
        "GOAT 1.61.0",
        "2026-12-11",
        "Shizuku 없이 연결, 태블릿 화면으로 보기, 절전 중 120Hz 유지를 추가하고, 연결과 화면 사용 흐름을 간결하게 바꿨습니다.",
        listOf("추가" to listOf(
            "Shizuku 없이 연결: 무선 디버깅의 페어링 코드를 알림에 한 번 입력하면 GOAT가 직접 셸 권한 도우미를 실행합니다. Android 13 이상에서는 재부팅 뒤 자동으로 다시 연결합니다.",
            "앱별 배율에 「태블릿 화면으로 보기」를 추가했습니다. 켜면 현재 화면에서 두 칸 화면이 켜지는 배율을 GOAT가 고릅니다.",
            "주사율 고정에 「절전 모드 다듬기」를 추가했습니다. 절전 모드의 CPU 70% 제한은 유지하고 60Hz 제한만 풀며, 절전 중 백그라운드 데이터를 허용합니다. 시스템이 설정을 되돌리면 다시 적용합니다.",
            "제스처바로 회전 고정 화면에 기여자(Arc-Jung)를 표시합니다."
        ), "변경" to listOf(
            "Shizuku나 GOAT 도우미가 연결되면 시스템 설정 권한과 사용 기록 접근을 자동으로 받습니다. 기능 화면 메뉴의 「권한 설정」은 없앴습니다.",
            "잠자기·다크 모드·GOS·촬영음 화면은 연결 카드 대신, 연결 전에 스위치를 누르면 연결 방법을 고르는 창을 띄웁니다.",
            "기능 화면의 소개 그림은 처음 들어갈 때만 보입니다.",
            "앱별 배율 「모두 기본으로」는 확인 없이 바로 실행하고 「실행 취소」로 되돌릴 수 있습니다.",
            "스위치 줄의 글자를 눌러도 스위치가 바뀌며, TalkBack이 제목·설명·상태를 한 번에 읽습니다. 카드 제목은 「제목」으로 알립니다.",
            "글자를 크게 키웠거나 애니메이션을 끈 경우 홈 타일 글자가 흐르지 않고 두 줄로 보입니다.",
            "클립보드 공유 TXT 파일 이름을 「날짜시간_첫 줄 요약.txt」로 바꿨습니다."
        ), "고침" to listOf(
            "클립보드 공유·TXT로 공유가 첫 시도에 실패하던 문제를 고쳤습니다.",
            "GOAT 도우미로 연결한 경우에도 재부팅 뒤 잠자기·다크 모드·GOS·촬영음 설정을 다시 적용합니다.",
            "업데이트 안내 카드에 태그가 그대로 보이던 문제와, 영어 홈의 「1 features on」 표기를 고쳤습니다."
        )),
        en = En(
            "Adds connecting without Shizuku, View as tablet and keeping 120 Hz in power saving, and simplifies connection and screen flows.",
            listOf("Added" to listOf(
            "Connect without Shizuku: enter the wireless debugging pairing code once in a notification and GOAT starts its own shell helper. On Android 13 and later it reconnects automatically after a reboot.",
            "View as tablet in Per-App Scale: GOAT picks the scale that opens the two-pane layout on the current screen.",
            "Power saving refinements in Lock Refresh Rate: keep the 70% CPU limit of power saving while removing its 60 Hz cap, and allow background data. GOAT reapplies them if the system resets them.",
            "The Gesture Bar Rotation Lock screen credits its contributor, Arc-Jung."
        ), "Changed" to listOf(
            "When Shizuku or the GOAT helper connects, GOAT grants itself the system settings permission and usage access. Permission setup was removed from feature screen menus.",
            "Doze, Dark Mode, GOS and Shutter Sound no longer show a connection card; tapping the switch before connecting opens a dialog to choose how to connect.",
            "Intro illustrations on feature screens appear only on the first visit.",
            "Reset All in Per-App Scale runs immediately and can be undone.",
            "Tapping the text of a switch row toggles the switch, TalkBack reads the title, description and state together, and card titles are marked as headings.",
            "With large text or animations removed, Home tiles show two still lines instead of scrolling text.",
            "Clipboard Share names TXT files \"date time_summary of the first line.txt\"."
        ), "Fixed" to listOf(
            "Clipboard Share and Share as TXT failing on the first attempt.",
            "Doze, Dark Mode, GOS and Shutter Sound settings were not reapplied after a reboot when connected through the GOAT helper.",
            "Raw tags on the update card and \"1 features on\" on the English Home screen."
        ))
        )
    ),
    Release(
        "GOAT 1.60.9",
        "2026-12-11",
        "클립보드 공유가 첫 시도에 실패하던 문제를 고치고, 파일 이름에 날짜·시간과 내용 요약을 넣었습니다(시험 버전).",
        listOf("고침" to listOf(
            "클립보드 공유·TXT로 공유에서 공유 창이 닫히자마자 임시 파일을 지워, 받는 앱이 파일을 읽기 전이면 전송이 실패하던 문제를 고쳤습니다. 임시 파일은 30분이 지난 뒤 다음 공유 때 정리합니다."
        ), "변경" to listOf(
            "TXT 파일 이름이 「날짜시간_첫 줄 요약.txt」(예: 261211_2105_회의 메모 다음 주 일정.txt)로 바뀌어, 받는 쪽에서 파일 이름만 보고 내용을 알 수 있습니다."
        )),
        en = En(
            "Clipboard sharing no longer fails on the first try, and shared files are named with the date, time and a summary (test version).",
            listOf("Fixed" to listOf(
            "Clipboard Share and Share as TXT deleted the temporary file as soon as the share sheet closed, so sending failed if the receiving app had not read it yet. Temporary files are now cleaned up at the next share after 30 minutes."
        ), "Changed" to listOf(
            "TXT files are now named \"date time_summary of the first line.txt\" (for example 261211_2105_Meeting notes for next week.txt), so the recipient can tell what the file contains from its name."
        ))
        )
    ),
    Release(
        "GOAT 1.60.8",
        "2026-12-11",
        "제스처바로 회전 고정 화면에 기여자를 표시하고, 영어 문구 하나를 고쳤습니다(시험 버전).",
        listOf("변경" to listOf(
            "「제스처바로 회전 고정」 화면 맨 아래에 이 기능을 만든 Arc-Jung 님을 표시합니다. 누르면 GitHub 프로필이 열립니다."
        ), "고침" to listOf(
            "영어 홈 화면에서 켜진 기능이 하나일 때 「1 features on」으로 나오던 문구를 「1 feature on」으로 고쳤습니다."
        )),
        en = En(
            "Contributor credit on the Gesture Bar Rotation Lock screen and an English wording fix (test version).",
            listOf("Changed" to listOf(
            "The Gesture Bar Rotation Lock screen now credits its contributor, Arc-Jung, at the bottom. Tap it to open the GitHub profile."
        ), "Fixed" to listOf(
            "The English Home screen showed \"1 features on\" when one feature was on. It now reads \"1 feature on\"."
        ))
        )
    ),
    Release(
        "GOAT 1.60.7",
        "2026-12-11",
        "연결은 기능을 켤 때 묻고, 자주 쓰는 화면은 더 짧아졌습니다(시험 버전).",
        listOf("변경" to listOf(
            "잠자기·다크 모드·GOS·촬영음 화면에서 연결 카드를 없앴습니다. 연결 전에도 스위치를 누를 수 있고, 누르면 그 자리에서 Shizuku 연결 또는 Shizuku 없이 연결을 고르는 창이 뜹니다.",
            "기능 화면의 소개 그림은 처음 들어갈 때만 보이고, 다음부터는 접혀 주 스위치가 위로 올라옵니다. 사용 방법은 ⋮ 메뉴에 그대로 있습니다.",
            "앱별 배율 「모두 기본으로」는 두 번 확인하는 대신 바로 실행하고, 알림의 「실행 취소」로 되돌릴 수 있습니다."
        )),
        en = En(
            "Connection is asked when you turn a feature on, and screens you use often are shorter (test version).",
            listOf("Changed" to listOf(
            "The connection card is gone from Doze, Dark mode, GOS and Shutter sound. You can tap the switch before connecting, and a dialog lets you connect with or without Shizuku right there.",
            "Intro illustrations on feature screens show only on your first visit, so the main switch sits higher afterwards. How to use is still in the ⋮ menu.",
            "Reset all in Per-app Scale now runs right away instead of asking twice, and Undo in the message puts the scales back."
        ))
        )
    ),
    Release(
        "GOAT 1.60.6",
        "2026-12-11",
        "글자를 크게 키운 사람과 화면 읽기(TalkBack) 사용자를 위해 다듬었습니다(시험 버전).",
        listOf("변경" to listOf(
            "스위치 줄의 글자를 눌러도 스위치가 켜지고 꺼집니다. TalkBack은 제목·설명·상태를 한 번에 읽습니다.",
            "카드 제목을 TalkBack에 「제목」으로 알려 제목 단위로 건너뛸 수 있습니다.",
            "글자를 크게 키웠거나 「애니메이션 효과 제거」를 켠 경우 홈 기능 타일의 글자가 흐르지 않고 두 줄로 보입니다.",
            "GOAT 안내 알약(토스트)을 TalkBack이 읽습니다.",
            "변경에 실패하면 어디서 다시 연결하면 되는지 알려 줍니다."
        ), "고침" to listOf(
            "업데이트 안내 카드에 「<sub>」 같은 태그가 그대로 보이던 문제를 고쳤습니다. 이제 기기 언어 쪽 요약만 보입니다."
        )),
        en = En(
            "Polished for large text and TalkBack users (test version).",
            listOf("Changed" to listOf(
            "Tapping the text of a switch row now toggles the switch. TalkBack reads the title, description and state together.",
            "Card titles are marked as headings, so TalkBack can jump between them.",
            "With large text or Remove animations on, home feature tiles show two still lines instead of scrolling text.",
            "TalkBack now reads GOAT's own toast messages.",
            "When a change fails, the message now says where to reconnect."
        ), "Fixed" to listOf(
            "The update card showed raw tags like <sub>. It now shows only the summary in your device language."
        ))
        )
    ),
    Release(
        "GOAT 1.60.5",
        "2026-12-11",
        "번거로운 단계와 중복 안내를 줄였습니다(시험 버전).",
        listOf("변경" to listOf(
            "Shizuku나 GOAT 도우미가 연결되면 시스템 설정 권한과 사용 기록 접근을 GOAT가 바로 받습니다. 권한 안내를 한 번 더 거치지 않아도 됩니다.",
            "기능 화면 메뉴에서 「권한 설정」을 뺐습니다. 권한이 필요하면 화면 안 카드가 안내합니다.",
            "「Shizuku 없이 연결」을 앱별 배율·카메라 촬영음 끄기 화면에서도 쓸 수 있습니다.",
            "제스처바로 회전 고정: 권한을 다 받으면 「처음 설정하기」 카드를 숨기고, 같은 권한 단추가 두 번 나오지 않게 했습니다.",
            "연결 전에는 스위치 아래 「다시 켜도 유지」 안내를 숨기고, 상태 표시줄 아이콘 숨기기에서 내부 이름을 뺐습니다."
        ), "고침" to listOf(
            "Shizuku 없이 GOAT 도우미로 연결한 경우에도 재부팅 뒤 잠자기·다크 모드·GOS·촬영음 설정을 다시 적용합니다.",
            "앱별 배율의 「PC 셸 도우미 끄기」가 다른 기능이 쓰는 도우미까지 끄던 문제를 고쳤습니다(단추 삭제)."
        )),
        en = En(
            "Fewer steps and less repeated guidance (test version).",
            listOf("Changed" to listOf(
            "When Shizuku or the GOAT helper connects, GOAT grants itself the system settings permission and usage access right away. No second permission guide.",
            "Removed Permission setup from feature screen menus. If a permission is needed, the card on the screen shows how.",
            "Connect without Shizuku is now also on Per-app Scale and Camera Shutter Sound.",
            "Gesture bar rotation: the setup card hides once both permissions are granted, and the same permission buttons no longer appear twice.",
            "Before connecting, the keep-after-restart note under switches is hidden, and status bar icon switches no longer show internal names."
        ), "Fixed" to listOf(
            "Doze, dark mode, GOS and shutter sound settings are reapplied after a reboot even when connected through the GOAT helper instead of Shizuku.",
            "Stop PC Shell Helper in Per-app Scale also stopped the helper other features use (button removed)."
        ))
        )
    ),
    Release(
        "GOAT 1.60.4",
        "2026-12-11",
        "「절전 모드에서도 120Hz」가 풀리면 다시 켭니다(시험 버전).",
        listOf("변경" to listOf("삼성 설정에서 CPU 70% 제한을 껐다 켜거나 업데이트로 60Hz 묶음이 다시 걸리면, GOAT가 알아채고 다시 풉니다. CPU 70% 제한 자체를 끈 경우는 그대로 둡니다.")),
        en = En(
            "Keep 120 Hz in Power saving now turns itself back on (test version).",
            listOf("Changed" to listOf("If the 60 Hz cap comes back after toggling the 70% CPU limit in Samsung Settings or after an update, GOAT notices and lifts it again. If you turn the 70% CPU limit off, GOAT leaves it off."))
        )
    ),
    Release(
        "GOAT 1.60.3",
        "2026-12-11",
        "Shizuku 없이도 GOAT가 스스로 권한을 얻을 수 있습니다(시험 버전).",
        listOf("추가" to listOf(
            "「Shizuku 연결이 필요합니다」 카드에 「Shizuku 없이 연결」이 생겼습니다. 무선 디버깅의 페어링 코드를 알림에 한 번 입력하면 GOAT가 직접 셸 권한 도우미를 띄웁니다.",
            "재부팅 뒤에도 GOAT가 무선 디버깅을 켜고 다시 연결합니다(Android 13 이상).",
            "PC로 띄운 GOAT 셸 도우미가 Shizuku가 하던 일을 모두 대신하고, 폰을 다시 켜기 전까지 계속 켜져 있습니다."
        )),
        en = En(
            "GOAT can now get its permissions without Shizuku (test version).",
            listOf("Added" to listOf(
                "The Shizuku connection card now has Connect without Shizuku. Enter the wireless debugging pairing code once in the notification, and GOAT starts its own shell helper.",
                "After a reboot, GOAT turns wireless debugging back on and reconnects (Android 13 and later).",
                "The GOAT shell helper started from a PC now does everything Shizuku did, and keeps running until you restart the phone."
            ))
        )
    ),
    Release(
        "GOAT 1.60.2",
        "2026-12-11",
        "앱별 배율에 「태블릿 화면으로 보기」가 생겼습니다(시험 버전).",
        listOf("추가" to listOf("앱별 배율에서 앱을 누르면 「태블릿 화면으로 보기」 스위치가 보입니다. 켜면 GOAT가 지금 화면에서 두 칸 화면이 켜지는 크기를 골라 줍니다. 숫자로 고르기는 「직접 고르기」에 있습니다.")),
        en = En(
            "Per-app scale now has View as tablet (test version).",
            listOf("Added" to listOf("Tap an app in Per-app Scale to see a View as tablet switch. Turn it on and GOAT picks the size that opens the wide two-pane layout on this screen. Number sizes are under Choose size manually."))
        )
    ),
    Release(
        "GOAT 1.60.1",
        "2026-12-10",
        "절전 모드에서도 120Hz를 쓸 수 있습니다(시험 버전).",
        listOf("추가" to listOf("「주사율 고정」에 「절전 모드 다듬기」가 생겼습니다. 삼성 절전 모드의 CPU 70% 제한은 그대로 두고 60Hz 묶음만 풀며, 절전 중 백그라운드 네트워크도 허용할 수 있습니다.")),
        en = En(
            "You can keep 120 Hz in Power saving (test version).",
            listOf("Added" to listOf("Refresh Rate now has Power Saving Tune-up. It keeps Samsung Power saving's 70% CPU limit but lifts the 60 Hz cap, and can allow background network while saving power."))
        )
    ),
    Release(
        "GOAT 1.60.0",
        "2026-12-10",
        "알약 모양과 알림·확인 창을 다듬고, 1.59 시험 버전의 개선을 정식으로 냈습니다.",
        listOf(
            "변경" to listOf(
                "버튼·칩·배지 같은 알약 모양의 양 끝을 곧은 변과 끊김 없이 이어지는 부드러운 곡선으로 바꿨습니다.",
                "불러오는 중 안내 글 끝의 「…」를 뺐습니다.",
                "긴 알림 글은 자르지 않고 줄을 바꿔 끝까지 보입니다.",
                "확인 창에서 확인을 빠르게 두 번 눌러도 한 번만 실행됩니다.",
                "전원 버튼 세 번 회전을 「제스처바로 회전 고정」(하단 제스처 바 3회 터치)으로 바꿨습니다. Shizuku 없이 「다른 앱 위에 표시」와 「시스템 설정 변경」 권한만으로 동작합니다(Arc-Jung 님 기여).",
                "갤럭시 Z 플립에서 「고급 화면 배율」에 커버 화면 DPI 설정이 생겼습니다.",
                "진단 파일에 앱별 화면 배율 지원 여부와 바꾼 앱 목록을 넣었습니다."
            ),
            "고침" to listOf(
                "자주 쓰는 기능 타일의 테두리 모서리가 찌그러져 보이던 문제와, 넓은 화면에서도 타일이 한 줄로만 놓이던 문제를 고쳤습니다."
            )
        ),
        en = En(
            "Refined pill shapes, notices and confirm dialogs, and released the 1.59 test improvements.",
            listOf(
                "Changed" to listOf(
                    "Pill shapes such as buttons, chips and badges now have smooth ends that flow from the straight edges without a break.",
                    "Removed the trailing \"…\" from loading messages.",
                    "Long notices now wrap to show the whole message instead of being cut off.",
                    "Tapping Confirm twice quickly in a dialog now runs the action only once.",
                    "Replaced the power-button triple press with Gesture Bar Rotation Lock (triple-tap the gesture bar). It works without Shizuku, using only Display over other apps and Modify system settings (contributed by Arc-Jung).",
                    "On Galaxy Z Flip, Advanced Display Scale now has a Cover Screen DPI setting.",
                    "The diagnostic file now includes per-app scale support and the list of changed apps."
                ),
                "Fixed" to listOf(
                    "Fixed squashed border corners on Favorites tiles and tiles staying in a single column on wide screens."
                )
            )
        )
    ),
    Release(
        "GOAT 1.59.4",
        "2026-11-30",
        "플립 커버 화면 DPI를 바꿀 수 있습니다(시험 버전).",
        listOf("추가" to listOf("갤럭시 Z 플립에서 「고급 화면 배율」에 커버 화면 DPI 설정이 생겼습니다. 커버 화면만 따로 바꾸고 기본값으로 되돌릴 수 있습니다.")),
        en = En(
            "You can change the Flip cover screen DPI (test version).",
            listOf("Added" to listOf("On Galaxy Z Flip, Advanced Display Scale now has a Cover Screen DPI setting that changes only the cover screen, with a button to restore the default."))
        )
    ),
    Release(
        "GOAT 1.59.3",
        "2026-11-30",
        "회전 기능 이름을 바꿨습니다(시험 버전).",
        listOf("변경" to listOf("회전 기능 이름을 「제스처바로 회전 고정」으로 바꿨습니다.")),
        en = En(
            "Renamed the rotation feature (test version).",
            listOf("Changed" to listOf("Renamed the rotation feature to Gesture Bar Rotation Lock."))
        )
    ),
    Release(
        "GOAT 1.59.2",
        "2026-11-30",
        "홈 화면 타일을 고쳤습니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "자주 쓰는 기능 타일의 테두리 모서리가 찌그러져 보이던 문제를 고쳤습니다.",
                "긴 기능 이름 때문에 넓은 화면에서도 기능 타일이 한 줄로만 놓이던 문제를 고쳤습니다.",
                "「하단 제스처 바 3회 터치로 회전 고정」의 이름을 「제스처 바 회전」으로 줄였습니다.",
                "앱별 배율을 지원하지 않는 기기 안내가 영어 화면에서도 영어로 나옵니다.",
                "숨은 기능을 다듬었습니다."
            )
        ),
        en = En(
            "Fixed home screen tiles (test version).",
            listOf(
                "Fixed" to listOf(
                    "Fixed the squashed border corners on Favorites tiles.",
                    "Fixed feature tiles staying in a single column on wide screens because of a long feature name.",
                    "Shortened the name of the gesture bar rotation feature to Gesture Bar Rotation.",
                    "The unsupported per-app scale message now follows the app language.",
                    "Polished hidden features."
                )
            )
        )
    ),
    Release(
        "GOAT 1.59.1",
        "2026-11-30",
        "회전 단축 동작을 제스처 바 터치로 바꿨습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "전원 버튼 세 번 회전을 「하단 제스처 바 3회 터치」로 바꿨습니다. Shizuku 없이 「다른 앱 위에 표시」와 「시스템 설정 변경」 권한만으로 동작합니다(Arc-Jung 님 기여).",
                "기능 화면 카드와 할 일 카드를 같은 틀로 맞췄습니다.",
                "진단 파일에 앱별 화면 배율 지원 여부와 바꾼 앱 목록을 넣었습니다.",
                "숨은 기능을 다듬었습니다."
            )
        ),
        en = En(
            "Rotation shortcut now uses gesture bar taps (test version).",
            listOf(
                "Changed" to listOf(
                    "Replaced the power-button triple press with Triple-tap gesture bar. It works without Shizuku, using only Display over other apps and Modify system settings (contributed by Arc-Jung).",
                    "Feature screen cards and to-do cards now share one layout.",
                    "The diagnostic file now includes per-app scale support and the apps you changed.",
                    "Polished hidden features."
                )
            )
        )
    ),
    Release(
        "GOAT 1.59.0",
        "2026-11-30",
        "화면 모서리·누름 표시·움직임을 새 표준으로 맞췄습니다.",
        listOf(
            "변경" to listOf(
                "카드·상자 모서리를 부드러운 둥근 사각으로 바꾸고, 카드 안 상자의 둥글기를 카드와 동심으로 맞췄습니다.",
                "누르면 누른 자리에서 옅은 잉크가 번집니다. 빨리 떼도 누른 표시가 잠깐 남습니다.",
                "나타남·접기·전환 움직임의 시간과 곡선을 하나로 맞췄습니다.",
                "확인 창·Shizuku 연결·권한 준비 카드·접는 줄·빈 목록 안내·경고 문구를 같은 모양으로 맞췄습니다.",
                "「전원 버튼 3번으로 회전 고정」을 「버튼으로 화면 회전」으로 바꾸고 화면을 볼륨 버튼 회전과 같은 짜임으로 다듬었습니다."
            )
        ),
        en = En(
            "Unified corners, press feedback and motion with the new standard.",
            listOf(
                "Changed" to listOf(
                    "Cards and boxes now use smooth rounded corners, and inner boxes are concentric with their card.",
                    "Pressing shows a soft ink spreading from where you touched, and the press stays visible briefly even on a quick tap.",
                    "Unified the timing and curves of appear, expand and transition animations.",
                    "Confirm dialogs, Shizuku and permission setup cards, expandable rows, empty lists and warnings now share one look.",
                    "Renamed the power-button rotation feature to Press to Rotate and aligned its screen with Volume Button Rotation."
                )
            )
        )
    ),
    Release(
        "GOAT 1.58.6",
        "2026-11-29",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다.")),
        en = En(
            "Polished hidden features (test version).",
            listOf("Changed" to listOf("Polished hidden features."))
        )
    ),
    Release(
        "GOAT 1.58.5",
        "2026-11-29",
        "화면 모서리·누름 표시·움직임을 새 표준으로 맞췄습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "카드·상자 모서리를 부드러운 둥근 사각으로 바꾸고, 카드 안 상자의 둥글기를 카드와 동심으로 맞췄습니다.",
                "누르면 누른 자리에서 옅은 잉크가 번집니다. 빨리 떼도 누른 표시가 잠깐 남습니다.",
                "나타남·접기·전환 움직임의 시간과 곡선을 하나로 맞췄습니다.",
                "확인 창·Shizuku 연결·권한 준비 카드·접는 줄·빈 목록 안내·경고 문구를 같은 모양으로 맞췄습니다.",
                "「전원 버튼 3번으로 회전 고정」을 「버튼으로 화면 회전」으로 바꾸고 화면을 볼륨 버튼 회전과 같은 짜임으로 다듬었습니다."
            )
        ),
        en = En(
            "Unified corners, press feedback and motion with the new standard (test version).",
            listOf(
                "Changed" to listOf(
                    "Cards and boxes now use smooth rounded corners, and inner boxes are concentric with their card.",
                    "Pressing shows a soft ink spreading from where you touched, and the press stays visible briefly even on a quick tap.",
                    "Unified the timing and curves of appear, expand and transition animations.",
                    "Confirm dialogs, Shizuku and permission setup cards, expandable rows, empty lists and warnings now share one look.",
                    "Renamed the power-button rotation feature to Press to Rotate and aligned its screen with Volume Button Rotation."
                )
            )
        )
    ),
    Release(
        "GOAT 1.58.4",
        "2026-11-13",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다.")),
        en = En(
            "Polished hidden features (test version).",
            listOf("Changed" to listOf("Polished hidden features."))
        )
    ),
    Release(
        "GOAT 1.58.3",
        "2026-11-13",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다.")),
        en = En(
            "Polished hidden features (test version).",
            listOf("Changed" to listOf("Polished hidden features."))
        )
    ),
    Release(
        "GOAT 1.58.2",
        "2026-11-13",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다.")),
        en = En(
            "Polished hidden features (test version).",
            listOf("Changed" to listOf("Polished hidden features."))
        )
    ),
    Release(
        "GOAT 1.58.1",
        "2026-11-12",
        "전원 버튼을 세 번 눌러 화면 회전을 바꿉니다(시험 버전).",
        listOf(
            "추가" to listOf(
                "「전원 버튼 세 번으로 회전」: 전원 버튼을 1.5초 안에 세 번 누르면 자동 회전을 켜고 끄거나, 흔들어서 회전처럼 지금 든 방향으로 한 번 돌린 뒤 다시 잠급니다. Shizuku가 필요합니다. 외부 기여자 Arc-Jung 님이 만들어 주셨습니다."
            )
        ),
        en = En(
            "Press the power button three times to change screen rotation (test version).",
            listOf(
                "Added" to listOf(
                    "Triple-press power to rotate: press the power button three times within 1.5 seconds to turn auto-rotate on or off, or to rotate once to the way you're holding the phone and lock again, like shake to rotate. Requires Shizuku. Contributed by Arc-Jung."
                )
            )
        )
    ),
    Release(
        "GOAT 1.58.0",
        "2026-11-12",
        "영어를 지원합니다.",
        listOf(
            "추가" to listOf(
                "앱 문구를 영어로 볼 수 있습니다. 앱 설정 → 언어에서 시스템 언어 따르기·한국어·English를 고를 수 있고, 언어마다 국기가 함께 나옵니다. Android 13부터는 시스템 설정의 앱별 언어에서도 바꿀 수 있습니다. 한국어·영어가 아닌 언어를 쓰는 기기에서는 영어로 나옵니다.",
                "앱이 영어일 때 공유 메뉴·빠른 설정 타일 이름과 변경 기록도 영어로 나옵니다."
            ),
            "고침" to listOf(
                "GOAT 안에서 업데이트하면 끝난 뒤 메인 화면이 뜨고 잠시 뒤 하나 더 겹쳐 뜨던 것을 고쳤습니다. 이 수정은 이번 버전에서 다음 버전으로 업데이트할 때부터 적용됩니다.",
                "좁은 화면·큰 글자에서 고급 화면 배율 맨 위 카드의 글이 글자 단위로 끊기던 것을 고쳤습니다."
            ),
            "변경" to listOf(
                "앱 설정의 「언어」는 「정보」 바로 위에 있습니다.",
                "문제 신고 진단 파일에 GOAT 화면이 언제 열리고 닫혔는지 기록을 더했습니다."
            )
        ),
        en = En(
            "English is now supported.",
            listOf(
                "Added" to listOf(
                    "The app can now be shown in English. In App Settings → Language, choose Follow system language, 한국어 or English, each shown with its flag. From Android 13 you can also change it in the system's per-app language settings. On devices set to a language other than Korean or English, the app is shown in English.",
                    "When the app is in English, the share menu and Quick Settings tile names and the changelog are in English too."
                ),
                "Fixed" to listOf(
                    "After updating from inside GOAT, the main screen opened and then a second one opened on top a moment later. This fix takes effect from the next update after this version.",
                    "On narrow screens or with large text, the text in the top card of Advanced Display Scale broke in the middle of words."
                ),
                "Changed" to listOf(
                    "Language in App Settings is now just above About.",
                    "The diagnostic file in Report a Problem now records when GOAT's screens opened and closed."
                )
            )
        )
    ),
    Release(
        "GOAT 1.57.5",
        "2026-11-12",
        "업데이트 뒤 메인 화면이 두 번 뜨지 않습니다(시험 버전).",
        listOf("고침" to listOf("GOAT 안에서 업데이트하면 끝난 뒤 메인 화면이 뜨고 잠시 뒤 하나 더 겹쳐 뜨던 것을 고쳤습니다. 시스템이 GOAT를 먼저 다시 열었으면 GOAT는 더 열지 않습니다.")),
        en = En(
            "The main screen no longer opens twice after an update (test version).",
            listOf("Fixed" to listOf("After updating from inside GOAT, the main screen opened and then a second one opened on top a moment later. If the system has already reopened GOAT, GOAT no longer opens another one."))
        )
    ),
    Release(
        "GOAT 1.57.4",
        "2026-11-12",
        "앱 안에서 언어를 바꾸면 메뉴 이름도 바로 바뀝니다(시험 버전).",
        listOf(
            "고침" to listOf("앱을 켜 둔 채 언어를 바꾸면 왼쪽 메뉴·홈 카드 이름, 홈의 전체·활성화·비활성화, 주사율 선택지가 이전 언어로 남던 것을 고쳤습니다."),
            "변경" to listOf("문제 신고 진단 파일에 GOAT 화면이 언제 열리고 닫혔는지 기록을 더했습니다.")
        ),
        en = En(
            "Menu names now change right away when you switch the language in the app (test version).",
            listOf(
                "Fixed" to listOf("After switching the language while the app was open, the side menu and Home card names, the All/On/Off tabs and the refresh rate options stayed in the previous language."),
                "Changed" to listOf("The diagnostic file in Report a Problem now records when GOAT's screens opened and closed.")
            )
        )
    ),
    Release(
        "GOAT 1.57.3",
        "2026-11-12",
        "언어 설정 위치를 옮겼습니다(시험 버전).",
        listOf("변경" to listOf("앱 설정의 「언어」를 맨 위에서 「정보」 바로 위로 옮겼습니다.")),
        en = En(
            "Moved the language setting (test version).",
            listOf("Changed" to listOf("Moved Language in App Settings from the top to just above About."))
        )
    ),
    Release(
        "GOAT 1.57.2",
        "2026-11-12",
        "공유 메뉴 이름과 변경 기록도 영어로 나옵니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "공유 메뉴·빠른 설정 타일에 뜨는 이름(TXT로 공유·클립보드 공유·전사문 저장·GOAT 플렉스 패널)이 영어 화면에서도 한국어로 나오던 것을 고쳤습니다.",
                "앱이 영어일 때 변경 기록도 영어로 보입니다(1.57.1부터)."
            )
        ),
        en = En(
            "Share menu names and the changelog now appear in English too (test version).",
            listOf(
                "Fixed" to listOf(
                    "Names shown in the share menu and Quick Settings tile (Share as TXT, Share Clipboard, Save Transcript, GOAT Flex Panel) stayed in Korean on English screens.",
                    "When the app is in English, the changelog is shown in English too (from 1.57.1)."
                )
            )
        )
    ),
    Release(
        "GOAT 1.57.1",
        "2026-11-12",
        "영어를 지원합니다(시험 버전).",
        listOf(
            "추가" to listOf(
                "앱 문구를 영어로 볼 수 있습니다. 앱 설정 → 언어에서 시스템 언어 따르기·한국어·English 중에서 고를 수 있고, 언어마다 국기가 함께 나옵니다. Android 13부터는 시스템 설정의 앱별 언어에서도 바꿀 수 있습니다. 한국어·영어가 아닌 언어를 쓰는 기기에서는 영어로 나옵니다.",
                "좁은 화면·큰 글자에서 고급 화면 배율 맨 위 카드의 글이 글자 단위로 끊기던 것을 고쳤습니다."
            )
        ),
        en = En(
            "English support (test version).",
            listOf(
                "Added" to listOf(
                    "GOAT is now available in English. Choose System language, 한국어 or English (with flags) in App Settings → Language. From Android 13 you can also change it in the system's per-app language settings. Devices set to other languages show English.",
                    "Fixed text breaking letter by letter in the top card of Advanced Display Scale on narrow screens with large fonts."
                )
            )
        )
    ),
    Release(
        "GOAT 1.57.0",
        "2026-11-11",
        "앱 내부 구조를 기능별로 정리했습니다.",
        listOf(
            "변경" to listOf(
                "모든 기능을 기능별로 나누고, 여러 기능이 함께 쓰는 코드는 한곳에 모았습니다. 한 기능을 고치거나 지울 때 다른 기능이 함께 망가지지 않게 하려는 정리이며, 화면과 동작은 같습니다."
            )
        )
    ),
    Release(
        "GOAT 1.56.2",
        "2026-11-11",
        "앱 내부 구조를 기능별로 나눴습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "모든 기능을 기능별 모듈로 나누고, 여러 기능이 함께 쓰는 코드는 공통 모듈 하나에 모았습니다. 한 기능을 고치거나 지울 때 다른 기능이 함께 망가지지 않게 하려는 정리이며, 화면과 동작은 같습니다."
            )
        )
    ),
    Release(
        "GOAT 1.56.1",
        "2026-11-11",
        "앱 내부 구조를 정리했습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "상단바 숨기기를 별도 기능 모듈로 나눴습니다. 동작은 같습니다. 접근성 설정의 입력 도우미 이름(구성요소)이 바뀌어, 예전 등록은 상단바 숨기기를 켜거나 끌 때 자동으로 정리됩니다."
            )
        )
    ),
    Release(
        "GOAT 1.56.0",
        "2026-11-11",
        "상단바 숨기기 중 입력칸을 한 번만 눌러도 키보드가 뜹니다.",
        listOf(
            "고침" to listOf(
                "상단바 숨기기를 켠 동안 입력칸을 두세 번 눌러야 키보드가 뜨던 문제를 고쳤습니다. 상단바 숨기기를 켜면 「GOAT 상단바 숨기기 입력 도우미」(접근성 서비스)가 함께 켜져, 입력칸을 누르는 순간 키보드에 자리를 비켜 줍니다. 숨기기를 끄면 같이 꺼집니다."
            )
        )
    ),
    Release(
        "GOAT 1.55.4",
        "2026-11-11",
        "상단바 숨기기 입력 도우미가 다른 앱 입력칸을 알아보게 고쳤습니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "1.55.3의 입력 도우미가 숨기기 창이 포커스를 쥔 동안 다른 앱 창의 입력칸을 읽지 못해 동작하지 않던 것을 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.55.3",
        "2026-11-11",
        "상단바 숨기기 중 입력칸을 한 번만 눌러도 키보드가 뜨게 했습니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "상단바 숨기기를 켜면 「GOAT 상단바 숨기기 입력 도우미」(접근성 서비스)가 함께 켜져, 입력칸을 누르는 순간 바로 키보드에 자리를 비켜 주고 그 입력칸을 다시 눌러 첫 누름에 키보드가 뜹니다. 숨기기를 끄면 같이 꺼집니다."
            )
        )
    ),
    Release(
        "GOAT 1.55.2",
        "2026-11-11",
        "상단바 숨기기의 입력칸 다시 누르기를 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "상단바 숨기기에서 입력칸을 다시 누를 자리를 더 넓은 기록 형식에서 읽고, 읽지 못하면 그 이유를 진단 파일에 남깁니다."
            )
        )
    ),
    Release(
        "GOAT 1.55.1",
        "2026-11-11",
        "상단바 숨기기 중 입력칸을 한 번만 눌러도 키보드가 뜨게 했습니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "상단바 숨기기를 켠 동안 입력칸을 두세 번 눌러야 키보드가 뜨던 것을, 포커스를 넘긴 뒤 같은 자리를 한 번 더 눌러 첫 누름에 뜨도록 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.55.0",
        "2026-11-11",
        "상단바 숨기기가 키보드를 막던 문제를 고쳤습니다.",
        listOf(
            "고침" to listOf(
                "Shizuku가 연결되지 않은 채 상단바 숨기기를 켜면 다른 앱 입력칸을 눌러도 키보드가 뜨지 않던 문제를 고쳤습니다. 이제 Shizuku 없이는 켜지지 않고, 켜 둔 채 연결이 끊기면 숨기기를 잠시 멈췄다가 다시 연결되면 다시 숨깁니다.",
                "Shizuku 끊김 알림의 동작하지 않는 기능 목록에 상단바 숨기기를 넣었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.54.0",
        "2026-11-11",
        "두 화면을 같은 DPI로 맞출 수 있습니다.",
        listOf(
            "추가" to listOf(
                "고급 화면 배율에 「두 화면 같은 DPI」를 더했습니다. 켜면 내부 화면도 외부와 같은 값을 써서, DPI가 바뀔 때 화면을 새로 띄우는 앱이 접고 펼 때 새로 고침되지 않게 합니다.",
                "내부 화면 보정 범위를 ±20에서 ±40으로 넓혔습니다."
            )
        )
    ),
    Release(
        "GOAT 1.53.1",
        "2026-11-11",
        "두 화면을 같은 DPI로 맞출 수 있습니다(시험 버전).",
        listOf(
            "추가" to listOf(
                "고급 화면 배율에 「두 화면 같은 DPI」를 더했습니다. 켜면 내부 화면도 외부와 같은 값을 써서, DPI가 바뀔 때 화면을 새로 띄우는 앱이 접고 펼 때 새로 고침되지 않게 합니다.",
                "내부 화면 보정 범위를 ±20에서 ±40으로 넓혔습니다."
            )
        )
    ),
    Release(
        "GOAT 1.53.0",
        "2026-11-11",
        "Shizuku 연결이 끊기면 알려 드리고, 접기·펼치기 새로 고침을 진단 파일에 남깁니다.",
        listOf(
            "추가" to listOf(
                "Shizuku 연결이 끊기면 다시 연결될 때까지 알림으로 알려 드립니다. 알림에 동작하지 않는 기능 이름이 나옵니다(재부팅 뒤 Shizuku가 켜지지 않았을 때 포함).",
                "알림의 [다시 연결]을 누르면 개발자 옵션과 무선 디버깅을 켜고 Shizuku를 엽니다. Wi-Fi가 꺼져 있으면 Wi-Fi 설정부터 열고, 페어링이 풀린 경우의 안내도 나옵니다.",
                "문제 신고 진단 파일에 최근 접기·펼치기 기록을 더했습니다. 그때 다시 만들어진 앱 화면(새로 고침)과 원인(바뀐 DPI·화면 크기 등)이 함께 남습니다."
            ),
            "변경" to listOf(
                "사용 통계에서 탭과 기간을 바꾸면 누른 자리에서 새 내용이 물방울처럼 번져 나옵니다. 불러오는 동안 화면이 비지 않습니다."
            ),
            "고침" to listOf(
                "플렉스 모드: 카메라·갤러리처럼 화면 방향을 고정한 앱에서도 반쯤 접으면 켜집니다. 켜질 때 진동도 더 빨리 울립니다.",
                "GitHub 웹 주소가 잠시 응답하지 않을 때(504) 업데이트 다운로드가 실패하던 것을, 같은 파일을 GitHub API 주소로 다시 받도록 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.26",
        "2026-11-11",
        "진단 파일로 접기·펼치기 새로 고침 원인을 찾습니다(시험 버전).",
        listOf(
            "추가" to listOf(
                "문제 신고 진단 파일에 최근 접기·펼치기 기록을 더했습니다. 그때 다시 만들어진 앱 화면(새로 고침)과 원인(바뀐 DPI·화면 크기 등)이 함께 남습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.25",
        "2026-11-08",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.24",
        "2026-11-08",
        "업데이트 받기를 더 튼튼하게 했습니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "GitHub 웹 주소가 잠시 응답하지 않을 때(504) 업데이트 다운로드가 실패하던 것을, 같은 파일을 GitHub API 주소로 다시 받도록 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.23",
        "2026-11-08",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.22",
        "2026-11-08",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.21",
        "2026-11-08",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.20",
        "2026-11-08",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.19",
        "2026-11-08",
        "Shizuku 연결 알림을 바로잡았습니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "Shizuku 끊김 알림을 밀어서 지워도 15초마다 다시 나타나던 문제를 고쳤습니다. 연결되면 알림은 그대로 저절로 사라집니다."
            ),
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.18",
        "2026-11-08",
        "Shizuku 연결 알림을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "Shizuku가 다시 연결되면 끊김 알림이 확실히 사라지도록, 알림이 떠 있는 동안 연결을 다시 확인합니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.17",
        "2026-11-08",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "Shizuku 다시 연결 때 페어링이 풀린 경우의 안내를 더했습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.15",
        "2026-11-08",
        "Shizuku 연결 안내와 사용 통계 전환을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "Shizuku가 필요한 기능을 켜 둔 채 연결이 끊기면, 다시 연결될 때까지 알림이 떠 있습니다. 알림에 동작하지 않는 기능 이름이 나옵니다.",
                "알림의 [다시 연결]을 누르면 개발자 옵션과 무선 디버깅을 켜고 Shizuku를 엽니다. Wi-Fi가 꺼져 있으면 Wi-Fi 설정부터 엽니다.",
                "사용 통계에서 탭과 기간을 바꾸면 누른 자리에서 새 내용이 물방울처럼 번져 나옵니다. 불러오는 동안 화면이 비지 않습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.14",
        "2026-11-08",
        "Shizuku 연결이 끊기면 알려 드립니다(시험 버전).",
        listOf(
            "추가" to listOf(
                "Shizuku 연결이 끊기면 알림으로 알려 드립니다. 알림을 누르면 무선 디버깅을 켜고 Shizuku를 열어, [시작]만 누르면 다시 연결됩니다.",
                "재부팅 뒤 Shizuku가 다시 켜지지 않았을 때도 알려 드립니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.13",
        "2026-11-08",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.12",
        "2026-11-07",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.11",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.10",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.9",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.8",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.7",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.6",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.5",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.4",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.3",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.2",
        "2026-11-06",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.1",
        "2026-11-06",
        "카메라·갤러리에서도 플렉스 모드가 켜지고, 진동이 빨라졌습니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "플렉스 모드: 카메라·갤러리처럼 화면 방향을 고정한 앱에서도 반쯤 접으면 켜집니다(1.42부터 유튜브로 먼저 켜야 하던 문제).",
                "플렉스 모드: 켜질 때 진동이 더 빨리 울립니다."
            )
        )
    ),
    Release(
        "GOAT 1.52.0",
        "2026-11-06",
        "플렉스 패널의 번쩍임과 조절바 움찔거림을 고치고, 아래쪽 반사를 더 흐리게 했습니다.",
        listOf(
            "고침" to listOf(
                "플렉스 패널: 밝은 장면에서 패널 전체가 번쩍이던 문제를 고쳤습니다.",
                "조절바 손잡이가 재생 위치가 바뀔 때마다 움찔거리던 문제를 고쳤습니다.",
                "플렉스 패널: 반사 블러를 위쪽 3분의 1은 그대로 두고, 그 아래는 갈수록 더 흐리게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.51.1",
        "2026-11-06",
        "플렉스 패널의 번쩍임과 조절바 움찔거림을 고쳤습니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "플렉스 패널: 밝은 장면에서 패널 전체가 번쩍이던 문제를 고쳤습니다.",
                "플렉스 패널: 재생 막대 손잡이가 움찔거리던 문제를 고쳤습니다.",
                "플렉스 패널: 반사 블러를 위쪽 3분의 1은 그대로 두고, 그 아래는 갈수록 더 흐리게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.51.0",
        "2026-11-06",
        "사용 통계를 정식 기능으로 넣고, 화면 문구·여백·모서리를 표준으로 맞췄습니다.",
        listOf(
            "새 기능" to listOf(
                "사용 통계: 화면 켠 시간, 잠금 해제·앱 실행·알림·화면 회전·펼치기·충전 횟수를 오늘·어제·7일·월·1년·전체로 보여 줍니다. 하루 평균, 이전 기간 대비 변화, 자주 연 앱과 알림이 많은 앱을 함께 보여 주고, 지난 기록은 기기 안에 계속 저장합니다."
            ),
            "변경" to listOf(
                "화면 문구를 격식 있는 표준어로 고치고, 각 화면의 실제 동작에 맞게 다듬었습니다. 기능 이름도 바꿨습니다(고급 화면 배율, 강제 다크 모드, 비행기 모드 무선 유지).",
                "여백·간격·모서리 둥글기를 구성요소별 표준 값으로 통일했습니다.",
                "위쪽 제목 줄은 흐림 효과만 남기고 아래로 옅어지는 그라데이션을 없앴습니다. 상태 표시줄까지 함께 흐려집니다.",
                "글자를 크게 하거나 화면이 좁아도 선택 칩의 글자가 잘리지 않게 했습니다.",
                "다른 언어를 넣을 준비로 화면 문구를 모두 언어 리소스로 옮겼습니다.",
                "숨은 기능을 다듬었습니다."
            ),
            "고침" to listOf(
                "비행기 모드 무선 유지·상태 표시줄 화면에서 권한이 없을 때 '권한 설정 필요' 안내가 나오지 않던 문제를 고쳤습니다.",
                "권한 설정 안내·문제 신고 공유 창에 GOAT 자신이 받는 앱으로 나오던 문제를 고쳤습니다.",
                "해상도 목록의 '·' 앞 띄어쓰기가 빠지던 문제를 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.8",
        "2026-11-05",
        "여백과 간격을 통일했습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "화면마다 조금씩 달랐던 여백과 간격을 구성요소별 표준 값으로 통일했습니다(화면·시트 가장자리, 아이콘과 글 사이, 배지, 아이콘 칸 크기 등).",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.7",
        "2026-11-05",
        "문구를 화면 맥락에 맞게 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "기능 이름과 문구를 각 화면의 실제 동작에 맞게 고쳤습니다(고급 화면 배율, 강제 다크 모드, 비행기 모드 무선 유지 등).",
                "글자를 크게 하거나 화면이 좁아도 선택 칩의 글자가 잘리지 않게 했습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.6",
        "2026-11-05",
        "화면 문구를 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "화면 문구를 격식 있는 표준어로 고쳤습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.5",
        "2026-11-04",
        "다른 언어를 넣을 준비를 했습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "화면 문구를 모두 언어 리소스로 옮겼습니다(다른 언어 지원 준비). 보이는 문구는 그대로입니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.4",
        "2026-11-04",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.3",
        "2026-11-04",
        "위쪽 블러를 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "상태 표시줄 칸에도 블러를 넣고, 덮는 색을 옅게 해 아래 내용이 흐리게 비치게 했습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.2",
        "2026-11-04",
        "상태 표시줄을 투명하게 바꿨습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "상단 상태 표시줄 칸을 투명하게 바꿨습니다. 제목 줄은 예전처럼 그라데이션 없이 보입니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.1",
        "2026-11-04",
        "숨은 기능을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.50.0",
        "2026-11-04",
        "클립보드 공유가 사진·파일도 원본 그대로 보내고, 화면 문구와 제목 줄을 다듬었습니다.",
        listOf(
            "새 기능" to listOf(
                "클립보드 공유: 'TXT로 공유'의 새 이름입니다. 복사한 글은 TXT로, 사진·파일은 원본 그대로 보냅니다. 여러 장도 한 번에 보냅니다.",
                "클립보드 공유: 사용 방법을 그림으로 바꾸고, [빠른 설정에 타일 추가] 버튼을 넣었습니다."
            ),
            "변경" to listOf(
                "빠른 설정 타일과 바로가기 아이콘을 새로 그렸습니다.",
                "화면 문구를 모두 다듬었습니다. 겹치거나 필요 없는 설명을 줄이고, 말투와 용어를 하나로 맞췄습니다.",
                "위쪽 제목 줄이 설정 앱처럼 아래로 갈수록 옅어져, 내용이 경계 없이 비쳐 지나갑니다.",
                "글자 크기를 키워도 사용 방법 그림 속 글자가 겹치지 않습니다.",
                "숨은 기능을 다듬었습니다."
            ),
            "고침" to listOf(
                "클립보드에 사진이 있을 때 깨진 글자로 든 TXT가 만들어지던 문제를 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.49.4",
        "2026-11-04",
        "문구와 위쪽 제목 줄을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "화면 문구를 모두 다시 다듬었습니다. 겹치거나 필요 없는 설명을 줄이고, 말투와 용어를 하나로 맞췄습니다.",
                "위쪽 제목 줄이 설정 앱처럼 아래로 갈수록 옅어지는 블러가 되어, 내용이 경계 없이 비쳐 지나갑니다."
            )
        )
    ),
    Release(
        "GOAT 1.49.3",
        "2026-11-04",
        "클립보드 공유 사용 방법에 그림을 넣었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "클립보드 공유 사용 방법을 그림으로 바꿨습니다: 타일 넣기 → 복사 → 타일 누르기 → 앱 고르기를 단계마다 그림으로 보여 줍니다."
            )
        )
    ),
    Release(
        "GOAT 1.49.2",
        "2026-11-04",
        "클립보드 공유 안내를 보강했습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "클립보드 공유: 점 세 개 메뉴에 '사용 방법'을 넣었습니다(타일·바로가기·공유 메뉴 쓰는 법, 보낼 수 있는 것, 개인정보).",
                "클립보드 공유: [빠른 설정에 타일 추가] 버튼으로 알림창 타일을 한 번에 넣을 수 있습니다(안드로이드 13 이상).",
                "클립보드 공유 화면의 안내 문구를 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.49.1",
        "2026-11-04",
        "클립보드 공유를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "'TXT로 공유'의 이름을 '클립보드 공유'로 바꿨습니다.",
                "클립보드에 복사한 이미지·파일을 원본 그대로 공유합니다. 전에는 이미지가 깨진 글자로 든 TXT가 됐습니다.",
                "여러 장을 한꺼번에 복사했으면 한 번에 여러 파일로 공유합니다.",
                "빠른 설정 타일과 바로가기 아이콘을 새로 그렸습니다."
            )
        )
    ),
    Release(
        "GOAT 1.49.0",
        "2026-11-04",
        "홈 화면을 새로 꾸미고 'TXT로 공유'를 정식 기능으로 넣었습니다.",
        listOf(
            "새 기능" to listOf(
                "TXT로 공유: 긴 글을 TXT 파일로 만들어 메신저 등으로 보냅니다. 다른 앱 공유 메뉴, 빠른 설정 타일, GOAT 아이콘을 길게 눌러 나오는 바로가기에서도 쓸 수 있습니다."
            ),
            "변경" to listOf(
                "홈 화면: 자주 쓰는 기능 4개를 맨 위에 모으고, 카테고리를 접고 펼 수 있는 카드로 바꿨습니다.",
                "카테고리 카드에 기능 아이콘과 (켜짐/전체) 개수를 넣고, 켜진 기능은 굵게, 꺼진 기능은 옅게 구분했습니다.",
                "자주 쓰는 기능과 카테고리는 '전체' 보기에서만 보이고, 활성화·비활성화 보기는 기능 타일만 보입니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.48.3",
        "2026-11-04",
        "새 홈 화면을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "홈 화면: 카테고리 줄마다 기능 아이콘과 (켜짐/전체) 개수를 넣고, 요약 줄에서 켜진 기능은 굵게, 꺼진 기능은 옅게 구분했습니다. 자주 쓰는 기능과 카테고리는 '전체' 보기에서만 보이고, 활성화·비활성화 보기는 기능 타일만 보입니다."
            )
        )
    ),
    Release(
        "GOAT 1.48.2",
        "2026-11-04",
        "새 홈 화면을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "홈 화면: 카테고리 카드를 변경 기록과 같은 접고 펴는 모양으로 바꿨습니다(칸 이름 아래에 들어 있는 기능 요약)."
            )
        )
    ),
    Release(
        "GOAT 1.48.1",
        "2026-11-04",
        "새 홈 화면을 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "홈 화면: 자주 쓰는 기능 4개를 맨 위에 모으고, 카테고리를 접고 펼 수 있는 카드로 바꿨습니다."
            )
        )
    ),
    Release(
        "GOAT 1.48.0",
        "2026-11-04",
        "메뉴와 홈 화면을 목적별 카테고리로 다시 묶어 찾기 쉽게 했습니다.",
        listOf(
            "변경" to listOf(
                "메뉴와 홈 화면을 하고 싶은 일 기준으로 묶었습니다: 화면 크기 · 화면 표시 · 상단바·조작 · 폴더블 · 배터리·성능 · 소리·연결 · 앱 정리.",
                "홈 화면 타일도 같은 칸 제목 아래에 모여, 기능을 더 빨리 찾을 수 있습니다.",
                "폴더블 기능은 접는 폰에서만 '폴더블' 칸으로 보입니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.47.0",
        "2026-11-03",
        "업데이트가 막힐 때 이유를 알려 주고, GitHub에서 직접 받는 길을 열어 둡니다.",
        listOf(
            "고침" to listOf(
                "앱 안 업데이트: '출처를 알 수 없는 앱 설치'가 꺼져 있어 업데이트가 막히면, 이유를 알려 주고 허용하는 설정 화면을 바로 엽니다.",
                "앱 안 업데이트가 실패하면 'GitHub에서 직접 받기' 버튼으로 릴리스 페이지를 바로 열 수 있습니다."
            )
        )
    ),
    Release(
        "GOAT 1.46.2",
        "2026-11-03",
        "업데이트가 막힐 때 안내를 고칩니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "앱 안 업데이트가 실패하면 'GitHub에서 직접 받기' 버튼으로 릴리스 페이지를 바로 열 수 있습니다."
            )
        )
    ),
    Release(
        "GOAT 1.46.1",
        "2026-11-03",
        "업데이트가 막힐 때 안내를 고칩니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "앱 안 업데이트: '출처를 알 수 없는 앱 설치'가 꺼져 있어 업데이트가 막히면, 이유를 알려 주고 허용하는 설정 화면을 바로 엽니다."
            )
        )
    ),
    Release(
        "GOAT 1.46.0",
        "2026-11-03",
        "업데이트나 재부팅 직후 플렉스 각도가 90°·180°로만 보이던 문제를 고쳤습니다.",
        listOf(
            "고침" to listOf(
                "플렉스 모드: 업데이트나 재부팅 직후 각도가 90°·180°로만 표시되던 문제를 고쳤습니다(Shizuku가 연결되면 세밀한 각도를 다시 읽습니다)."
            )
        )
    ),
    Release(
        "GOAT 1.45.1",
        "2026-11-03",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "플렉스 모드: 업데이트나 재부팅 직후 각도가 90°·180°로만 표시되던 문제를 고쳤습니다(Shizuku가 연결되면 세밀한 각도를 다시 읽습니다)."
            )
        )
    ),
    Release(
        "GOAT 1.45.0",
        "2026-11-03",
        "GOAT 패널이 더 또렷한 유리 버튼으로 바뀌고, 패널이 안 보이거나 종료되던 문제를 고쳤습니다.",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 점 세 개 메뉴의 'GOAT 패널 설정'을 '패널 설정'으로 줄였습니다.",
                "플렉스 모드: 각도 조절바 손잡이를 빠르게 끌어도 손가락에 바로 붙어 따라옵니다.",
                "플렉스 모드: GOAT 패널 바닥은 영상이 더 비치고, 버튼은 크기와 비율에 맞는 곡면 빛을 가진 또렷한 유리 표면으로 바꿨습니다.",
                "플렉스 모드: 탐색·재생 아이콘을 키우고, 반사 변화를 더 부드럽게 했습니다.",
                "플렉스 모드: GOAT 패널이 떠야 할 때 보이지 않던 문제와, 보호된 영상으로 바뀔 때 GOAT가 종료되던 문제를 고쳤습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.12",
        "2026-11-03",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "플렉스 모드: 보호된 영상과 일반 영상이 바뀌는 순간 GOAT가 종료되던 문제를 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.11",
        "2026-11-03",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 버튼의 곡면 빛을 크기와 가로세로 비율에 맞춰 계산해, 큰 버튼은 넓은 쿠션처럼, 긴 카드는 얕고 길게 보이게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.10",
        "2026-11-03",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 버튼의 곡면 빛을 크기에 맞게 키워, 큰 버튼이 평평하고 어둡게 보이지 않게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.9",
        "2026-11-03",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 버튼이 볼록하게 튀어나와 보이던 테두리 빛과 아래 그늘을 다시 뺐습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.8",
        "2026-11-03",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 버튼에 위쪽 가장자리 빛과 아래쪽 안쪽 그늘을 더해 더 액상 유리처럼 보이게 하고, 밝은 장면에서 아이콘 대비를 높였습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.7",
        "2026-11-03",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 바닥은 영상이 더 비치고 버튼은 더 또렷한 표면으로 바꿨고, 탐색·재생 아이콘을 키우고 반사 변화를 더 부드럽게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.6",
        "2026-11-03",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.5",
        "2026-11-03",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.4",
        "2026-11-03",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.3",
        "2026-11-03",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.2",
        "2026-11-03",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "플렉스 모드: GOAT 패널이 떠야 할 때 보이지 않던 문제를 막고, 원인을 진단 로그에 남깁니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.1",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 점 세 개 메뉴의 'GOAT 패널 설정'을 '패널 설정'으로 줄였습니다.",
                "플렉스 모드: 각도 조절바 손잡이를 휙휙 끌어도 손가락에 바로 붙어 따라옵니다.",
                "플렉스 모드: 각도 범위 설명을 '세로 화면에서 접어'로 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.44.0",
        "2026-11-02",
        "앱에서 나가면 GOAT 패널이 닫히고, 업데이트 뒤 남던 설치 파일을 지웁니다.",
        listOf(
            "고침" to listOf(
                "플렉스 모드: 접은 채로 홈이나 다른 앱으로 나가면 GOAT 패널이 닫히고, 다시 돌아오면 다시 뜹니다.",
                "앱 안에서 업데이트한 뒤 내려받은 설치 파일을 지워 앱이 차지하는 용량이 약 5MB 줄었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.43.1",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "고침" to listOf(
                "플렉스 모드: 접은 채로 홈이나 다른 앱으로 나가면 GOAT 패널이 닫히고, 다시 돌아오면 다시 뜹니다."
            )
        )
    ),
    Release(
        "GOAT 1.43.0",
        "2026-11-02",
        "플렉스 모드에 GOAT 조작 패널이 생기고, 기울여도 풀리지 않습니다.",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 세로 화면에서 펼친 화면을 접을 때 켜지고, 켜진 뒤에는 기울이거나 돌려도 풀리지 않습니다.",
                "플렉스 모드: 넷플릭스처럼 자체 조작 화면이 없는 앱에서 쓰는 GOAT 조작 패널(재생·이동·진행·밝기·음량·잠금)을 더했습니다.",
                "플렉스 모드: GOAT 패널에 위 화면이 실시간으로 비치는 리퀴드 글래스 효과와 포스터·앱 색 분위기 조명을 넣었습니다.",
                "플렉스 모드: 점 세 개 메뉴의 'GOAT 패널 설정'에서 분위기 조명·블러·보일 버튼을 고를 수 있습니다.",
                "플렉스 모드: 패널을 그리는 부담을 크게 줄여 더 가볍게 움직입니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.34",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 점검(QA)을 마치고 쓰지 않는 코드를 정리했으며, 120Hz 화면에서 반사 계산을 절반으로 줄였습니다(안정 버전 후보)."
            )
        )
    ),
    Release(
        "GOAT 1.42.33",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 설정을 점 세 개 메뉴의 'GOAT 패널 설정'으로 옮겼습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.32",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 반사를 만드는 계산을 더 가볍게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.31",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 실시간 반사 캡처를 초당 10장으로 고정했습니다(움직임은 화면 주사율에 맞춰 부드럽게 이어집니다)."
            )
        )
    ),
    Release(
        "GOAT 1.42.30",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널을 그리는 부담을 크게 줄였습니다(모양은 그대로)."
            )
        )
    ),
    Release(
        "GOAT 1.42.29",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 바닥 반사 블러 30%, 버튼 유리 블러 60dp를 기본값으로 했습니다(조절 범위도 넓힘)."
            )
        )
    ),
    Release(
        "GOAT 1.42.28",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 바닥 반사 블러가 아래로 갈수록 더 완만하게 커지도록 기본값을 바꾸고, 버튼 유리 블러를 최대 60dp까지 세게 걸 수 있게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.27",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 실험실에 바닥 반사 블러와 버튼 유리 블러를 조절하는 설정을 더했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.26",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 앰비언트를 앱 색상으로 고르면 포스터가 있어도 앱 아이콘 색만 쓰게 고쳤습니다.",
                "플렉스 모드: 바닥 반사는 전체적으로 더 선명하게, 버튼 유리는 더 뿌옇게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.25",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 반사 블러가 접는 선에서 멀어질수록 더 적극적으로 커지게 했습니다(5%에 10dp, 10%에 24dp, 25%에 48dp)."
            )
        )
    ),
    Release(
        "GOAT 1.42.24",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 반사 윗부분 블러를 조금 더 먹였습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.23",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 세로 화면에서 펼친 화면을 일정 각도로 굽혔을 때만 켜지고, 켜진 뒤에는 기울여도 풀리지 않게 했습니다.",
                "플렉스 모드: 진단 로그에 GOAT 패널 유리 효과가 실제로 동작하는지 남깁니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.22",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 반사 윗부분(접는 선 가까운 쪽)을 조금 더 부드럽게 흐리게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.21",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 반사가 영상 프레임을 거의 버리지 않고 따라가도록 처리 속도를 크게 높이고, 반사에 원본 칸이 보이던 것을 고치는 것을 시험합니다.",
                "플렉스 모드: 실시간일 때 패널 머리글에 실제 초당 갱신 수를 보여 줍니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.20",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 반사 갱신을 초당 최대 60장으로 올리는 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.19",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 너무 밝은 포스터·앱 색은 자동으로 어둡게 하고, 접는 선 가까운 반사 원본 화질과 갱신 속도를 올리는 것을 시험합니다.",
                "플렉스 모드: 아이콘 그림자를 옅게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.18",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 반사가 영상과 함께 실시간으로 움직이게 하는 것을 시험합니다.",
                "플렉스 모드: 패널 머리글의 앰비언트 표시를 누르면 실시간·포스터·앱 색상·없음을 바로 고를 수 있게 했습니다(넷플릭스 등은 기본 포스터).",
                "플렉스 모드: 카드 왼쪽 위 회색 선을 없애고, 글자·아이콘 그림자와 반사 화질을 다듬는 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.17",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 포스터를 전체적으로 더 부드럽게 흐려 보여 주는 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.16",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 버튼을 훨씬 둥근 리퀴드 모양으로 바꾸고, 반사색·글자 그림자·탐색 아이콘을 다듬는 것을 시험합니다.",
                "플렉스 모드: 패널이 처음 나타날 때 분홍빛이 잠깐 보이던 문제를 고쳤습니다.",
                "플렉스 모드: 포스터와 앱 아이콘 색을 흐린 빛으로 보여 주는 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.15",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 카드를 굴절·테두리 빛이 있는 리퀴드 글래스로 그리는 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.14",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널에서 재생 속도와 전체 화면 버튼을 빼고, 밝기와 음량을 아래 줄에서 바로 끌어 조절하게 하는 것을 시험합니다.",
                "플렉스 모드: 패널 위 경계가 위 화면 색(검은 여백이면 검은색)으로 부드럽게 이어지고, 포스터를 뒤집지 않고 선명하게 보여 주는 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.13",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 포스터 반사도 더 또렷하게 하고, 접는 선 경계가 자연스럽게 이어지게 하는 것을 시험합니다.",
                "플렉스 모드: 아래 내비게이션 버튼이 있는 기기에서 GOAT 패널 위 경계가 접는 선보다 높게 오던 문제를 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.12",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 접는 선 바로 아래 반사를 4배 해상도로 그려 더 또렷하게 하는 것을 시험합니다.",
                "플렉스 모드: 반사가 바뀌다 멈추기를 반복하지 않고 다음 장면까지 이어서 흐르게 하는 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.11",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널 카드가 장면 색(따뜻한 장면은 주황, 차가운 장면은 파랑)을 더 분명하게 띠고, 반사의 밝고 어두운 차이를 살리는 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.10",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널의 조절바를 GOAT 리퀴드 조절바로 바꾸고, 아래 버튼에 지금 값(속도·밝기·음량)을 보여 주는 것을 시험합니다.",
                "플렉스 모드: 재생 속도를 바꿔도 예전 값으로 돌아가 보이던 문제를 고치고, 앱이 속도 변경을 받지 않으면 알려 주는 것을 시험합니다.",
                "플렉스 모드: 영상 아래 검은 띠를 건너뛰어 반사가 영상 끝부터 또렷하게 비치게 하고, 어두운 장면을 보호 화면으로 잘못 보던 것을 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.9",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: GOAT 패널에 비치는 위 화면의 위치를 정확히 맞추고, 색을 더 선명하게 하는 것을 시험합니다.",
                "플렉스 모드: 보호된 영상에서도 포스터나 앱 색으로 은은한 빛을 보여 주는 것을 시험합니다.",
                "플렉스 모드: 화면을 돌린 뒤 GOAT 패널이 화면을 너무 많이 덮던 문제를 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.8",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 까딱으로 켜 둔 상태에서도 가로 화면에서는 켜지지 않게 하는 것을 시험합니다.",
                "플렉스 모드: GOAT 패널의 등장·퇴장 움직임과 화면 색 반응 속도를 시험합니다."
            )
        )
    ),
    Release(
        "GOAT 1.42.7",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf("변경" to listOf("플렉스 모드: GOAT 패널에 위 화면이 비치는 반사와 GOAT 리퀴드 재질을 시험합니다."))
    ),
    Release(
        "GOAT 1.42.6",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf("변경" to listOf("플렉스 모드: GOAT 패널이 앱의 재생 정보를 받지 못하던 것을 고쳐 시험합니다."))
    ),
    Release(
        "GOAT 1.42.5",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf("변경" to listOf("플렉스 모드: GOAT 패널의 유리 화면과 화면 색을 따라가는 빛을 시험합니다."))
    ),
    Release(
        "GOAT 1.42.4",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf("변경" to listOf("플렉스 모드: GOAT 패널이 앱의 재생 정보를 받는 방법을 고쳐 시험합니다."))
    ),
    Release(
        "GOAT 1.42.3",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf("변경" to listOf("플렉스 모드: 앱별로 'GOAT 패널'을 고르면 반쯤 접었을 때 아래 절반에 조작 패널을 띄우는 것을 시험합니다.", "숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.42.2",
        "2026-11-02",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf("변경" to listOf("숨은 기능의 시험 항목을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.42.1",
        "2026-11-02",
        "플렉스 모드를 시험합니다(시험 버전).",
        listOf("변경" to listOf("플렉스 모드: 반쯤 접을 때 화면이 세로로 돌아가면 가로로 되돌리는 것을 시험합니다.", "숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.42.0",
        "2026-11-02",
        "넷플릭스·디즈니+가 플렉스 모드에서 앱 자체 화면을 씁니다.",
        listOf("변경" to listOf("플렉스 모드: 넷플릭스·디즈니+·프라임 비디오는 삼성 플렉스 패널 대신 앱에 들어 있는 플렉스 화면(위 영상·아래 조작)을 씁니다."))
    ),
    Release(
        "GOAT 1.41.3",
        "2026-11-02",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf("변경" to listOf("숨은 기능의 시험 항목을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.41.2",
        "2026-11-02",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf("변경" to listOf("숨은 기능의 시험 항목을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.41.1",
        "2026-11-02",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf("변경" to listOf("숨은 기능의 시험 항목을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.41.0",
        "2026-11-02",
        "플렉스 모드 각도 조절바가 더 부드럽게 움직입니다.",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 각도 조절바 손잡이가 끄는 손가락을 바로 따라가고, 지금 각도 바늘이 떨리지 않고 매끄럽게 움직입니다.",
                "플렉스 모드: 손잡이를 붙들어 세밀 조절을 열면 손잡이가 펼쳐지는 눈금과 함께 곧바로 가운데로 갑니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.40.2",
        "2026-11-02",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.40.1",
        "2026-11-02",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.40.0",
        "2026-11-01",
        "플렉스 모드가 펼친 상태에서 접을 때만 켜집니다.",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 삼성 플렉스 모드처럼 펼친 상태에서 반쯤 접을 때만 켜집니다. 닫힌 상태에서 반쯤 펼치는 중에는 켜지지 않습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.39.4",
        "2026-11-01",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.39.3",
        "2026-11-01",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.39.2",
        "2026-11-01",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.39.1",
        "2026-11-01",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.39.0",
        "2026-11-01",
        "흔들어서 화면 회전 중에는 회전 버튼을 숨깁니다.",
        listOf(
            "변경" to listOf(
                "흔들어서 화면 회전: '회전 버튼 숨기기'를 켜 두면(기본) 폰을 돌릴 때 뜨는 회전 버튼이 나오지 않습니다. 흔들기 회전을 끄면 원래대로 돌아갑니다."
            )
        )
    ),
    Release(
        "GOAT 1.38.0",
        "2026-11-01",
        "흔들어서 화면 회전에 회전 버튼 설정 바로가기를 넣었습니다.",
        listOf(
            "추가" to listOf(
                "흔들어서 화면 회전 화면에서 폰을 돌리면 뜨는 회전 버튼을 끄는 삼성 설정으로 바로 갈 수 있습니다."
            )
        )
    ),
    Release(
        "GOAT 1.37.0",
        "2026-11-01",
        "알림에도 고른 염소 아이콘이 나옵니다.",
        listOf(
            "변경" to listOf(
                "GOAT 알림에 앱 설정 → 염소 아이콘에서 고른 아이콘이 함께 나옵니다. 아이콘을 바꾸면 떠 있는 알림도 바로 바뀝니다.",
                "앱 기본 아이콘(알림 모서리·앱 정보)을 톱니로 바꿨습니다.",
                "톱니 아이콘의 염소를 더 크게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.36.0",
        "2026-11-01",
        "염소 아이콘에 설정 톱니 모양을 더했습니다.",
        listOf(
            "추가" to listOf(
                "앱 설정 → 염소 아이콘에서 '톱니'를 고를 수 있습니다. 은색 톱니 안에 염소가 있는 무채색 아이콘으로, 앱 아이콘과 앱 안 로고가 함께 바뀝니다."
            )
        )
    ),
    Release(
        "GOAT 1.35.0",
        "2026-11-01",
        "삼성 카메라에서 플렉스 모드가 켜지지 않던 문제를 고쳤습니다.",
        listOf(
            "변경" to listOf(
                "플렉스 모드: 삼성 카메라처럼 앱 이름을 잘못 읽던 앱에서도 앱별 설정대로 동작합니다.",
                "메뉴 이름을 '자동 플렉스 모드'에서 '플렉스 모드'로 바꿨습니다."
            )
        )
    ),
    Release(
        "GOAT 1.34.0",
        "2026-11-01",
        "반쯤 접은 채 폰을 돌릴 때마다 자동 플렉스 모드가 울리던 문제를 고쳤습니다.",
        listOf(
            "변경" to listOf(
                "자동 플렉스 모드: 반쯤 접은 채 세로·가로로 돌려도 한 번 접을 때 한 번만 울립니다."
            )
        )
    ),
    Release(
        "GOAT 1.33.0",
        "2026-11-01",
        "사이드 메뉴가 더 빨리 열립니다.",
        listOf(
            "변경" to listOf(
                "사이드 메뉴 항목이 차례로 나타나는 시간을 줄였습니다. 메뉴가 많아도 0.4초 안에 모두 보입니다.",
                "자동 플렉스 모드: 켜질 때 어느 앱이었는지 진단 로그에 남깁니다."
            )
        )
    ),
    Release(
        "GOAT 1.32.0",
        "2026-11-01",
        "홈 화면에서 반쯤 접으면 자동 플렉스 모드가 울리던 문제를 고쳤습니다.",
        listOf(
            "변경" to listOf(
                "자동 플렉스 모드: 홈 화면에서는 반쯤 접어도 플렉스 모드를 켜지 않고 진동도 울리지 않습니다."
            )
        )
    ),
    Release(
        "GOAT 1.31.0",
        "2026-10-31",
        "염소 아이콘에 흰 염소 실루엣을 더했습니다.",
        listOf(
            "추가" to listOf(
                "앱 설정 → 염소 아이콘에서 흰 염소가 걷는 옆모습 실루엣을 고를 수 있습니다. 앱 아이콘과 앱 안 로고가 함께 바뀝니다."
            )
        )
    ),
    Release(
        "GOAT 1.30.0",
        "2026-10-30",
        "자동 플렉스 모드 화면을 정리했습니다.",
        listOf(
            "변경" to listOf(
                "자동 플렉스 모드 화면에서 쓰지 않는 스크롤 휠 위치와 터치패드 제스처 도움말을 뺐습니다."
            )
        )
    ),
    Release(
        "GOAT 1.29.0",
        "2026-10-30",
        "폴드8용 자동 플렉스 모드를 정식 기능으로 넣었습니다.",
        listOf(
            "추가" to listOf(
                "자동 플렉스 모드: 폴드8을 노트북처럼 반쯤 접으면 플렉스 모드를 대신 켜 줍니다(편의 기능 메뉴).",
                "기본으로 유튜브·카메라·갤러리에서 동작하고, 다른 앱은 앱별로 켤 수 있습니다.",
                "살짝 접었다 펴는 '까딱'으로 켜고 끄기, 가까이 접을 때 밝기 고정을 고를 수 있습니다."
            ),
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.28.1",
        "2026-10-30",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.28.0",
        "2026-10-30",
        "고급 화면 배율 설정의 자동 적용 스위치를 그림 카드 안으로 옮겼습니다.",
        listOf(
            "변경" to listOf(
                "고급 화면 배율 설정의 자동 적용 스위치를 다른 기능처럼 맨 위 그림 카드 안으로 옮겼습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.27.1",
        "2026-10-28",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.27.0",
        "2026-10-25",
        "상단바를 숨긴 동안 키보드가 늦게 뜨던 문제를 고쳤습니다.",
        listOf(
            "변경" to listOf(
                "상단바를 숨긴 동안 입력란을 눌러도 키보드가 늦게 뜨거나 두세 번 눌러야 하던 문제를 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.26.1",
        "2026-10-24",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.26.0",
        "2026-10-24",
        "듀얼 메신저·보안 폴더에 생긴 GOAT를 자동으로 지웁니다.",
        listOf(
            "변경" to listOf(
                "예전 업데이트로 듀얼 메신저·보안 폴더에 하나 더 깔린 GOAT를 Shizuku가 연결되면 자동으로 지웁니다."
            )
        )
    ),
    Release(
        "GOAT 1.25.0",
        "2026-10-24",
        "업데이트할 때 GOAT가 하나 더 생기던 문제를 고치고 화면을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "Shizuku로 업데이트하면 듀얼 메신저·보안 폴더에도 GOAT가 깔려 하나 더 생기던 문제를 고쳤습니다.",
                "스위치를 누를 때 손잡이가 잠깐 사라지던 문제를 고쳤습니다.",
                "큰 글자나 좁은 화면에서 명령어·단위·설정 경로가 어색하게 줄바꿈되던 곳을 고쳤습니다.",
                "쓸 수 없는 스위치는 제목도 흐리게 보이도록 화면마다 맞췄습니다.",
                "가만히 있을 때 화면을 계속 다시 그리던 것을 줄여 배터리를 덜 씁니다.",
                "DPI 변경 안내의 '(으)로'를 숫자에 맞게 고치고, 권한 설명과 문구를 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.9",
        "2026-10-24",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.8",
        "2026-10-24",
        "화면 곳곳을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "스위치를 누를 때 손잡이가 잠깐 사라지던 문제를 고쳤습니다.",
                "큰 글자나 좁은 화면에서 명령어·단위·설정 경로가 어색하게 줄바꿈되던 곳을 고쳤습니다.",
                "쓸 수 없는 스위치는 제목도 흐리게 보이도록 화면마다 맞췄습니다.",
                "DPI 변경 안내의 '(으)로'를 숫자에 맞게 고치고, 권한 설명과 문구를 다듬었습니다.",
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.7",
        "2026-10-24",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.6",
        "2026-10-24",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.5",
        "2026-10-23",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.4",
        "2026-10-23",
        "알림 아이콘을 바꾸고 숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "상단바 알림의 염소 아이콘을 더 둥글고 통통하게 바꿨습니다.",
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.3",
        "2026-10-23",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.2",
        "2026-10-23",
        "숨은 기능을 다듬었습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.1",
        "2026-10-23",
        "숨은 기능을 더했습니다(시험 버전).",
        listOf(
            "변경" to listOf(
                "숨은 기능에 시험 항목을 더했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.24.0",
        "2026-10-23",
        "쓸 수 없는 기능은 메뉴에서 숨기고, 앱별 화면 배율 안내 문구를 바로잡았습니다.",
        listOf(
            "변경" to listOf(
                "이 기기에서 쓸 수 없는 기능(주사율 고정, 앱별 화면 배율, GOS 끄기, 촬영음 끄기 등)은 메뉴와 홈에 보이지 않게 했습니다."
            ),
            "수정" to listOf(
                "앱별 화면 배율을 지원하지 않는 기기에서 'One UI 9 이상 필요'로 잘못 안내하던 문구를 고쳤습니다. 이 기능은 폴드처럼 큰 화면 기기에만 있습니다."
            )
        )
    ),
    Release(
        "GOAT 1.23.0",
        "2026-10-23",
        "염소 테두리 물결을 끊김 없이 잇고, 누르면 더 꿀렁이게 했습니다.",
        listOf(
            "수정" to listOf(
                "염소 아이콘 테두리가 몇 초마다 뚝 끊기던 것을 고쳐, 끊김 없이 계속 이어서 일렁입니다.",
                "염소를 누르면 테두리가 더 크게 꿀렁였다가 잦아듭니다."
            )
        )
    ),
    Release(
        "GOAT 1.22.0",
        "2026-10-23",
        "염소 아이콘 테두리를 물방울 고리로 다시 그렸습니다.",
        listOf(
            "변경" to listOf(
                "염소 아이콘을 원 모양으로 바꾸고, 테마색 테두리가 물결처럼 두께를 바꾸며 천천히 일렁이게 했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.21.0",
        "2026-10-23",
        "염소 아이콘에 테마색 테두리를 둘렀습니다.",
        listOf(
            "변경" to listOf(
                "염소 아이콘에 테마색 테두리를 둘렀습니다. 염소가 출렁일 때 테두리도 함께 일렁입니다."
            )
        )
    ),
    Release(
        "GOAT 1.20.0",
        "2026-10-23",
        "사이드바 검색창 폭을 맞췄습니다.",
        listOf(
            "수정" to listOf(
                "사이드바 설정 검색창의 폭을 위아래 항목과 같게 맞췄습니다."
            )
        )
    ),
    Release(
        "GOAT 1.19.0",
        "2026-10-23",
        "설정 검색을 더하고, 켜기 스위치와 재부팅 뒤 자동 적용을 한곳에 모았습니다.",
        listOf(
            "추가" to listOf(
                "사이드바에서 설정 이름으로 검색할 수 있습니다. 기능 안의 설정 이름이나 초성(예: ㅂㄹ)으로도 찾습니다."
            ),
            "변경" to listOf(
                "흔들어서 화면 회전·볼륨 버튼 회전·촬영음 끄기·GOS 끄기·잠자기 모드 끄기·앱 다크 모드 강제의 켜기 스위치를 기능 소개 카드로 옮겼습니다.",
                "'다시 켜지면 자동으로 끄기'·'재부팅 뒤 다시 켜기'·'기본으로 풀리면 되돌리기' 옵션을 켜기 스위치에 합쳤습니다. 켜 두면 재부팅이나 업데이트 뒤에도 자동으로 다시 적용합니다.",
                "주사율 고정·비행기 모드 무선·상태 표시줄의 소개 그림을 새로 그렸습니다."
            )
        )
    ),
    Release(
        "GOAT 1.18.0",
        "2026-10-22",
        "볼륨 버튼 회전을 접힘·펼침별로 설정하고, 길게 누름과 주사율 표시를 고쳤습니다.",
        listOf(
            "추가" to listOf(
                "볼륨 버튼 회전: 폴드에서 접었을 때와 펼쳤을 때 '반대 방향으로'·'카메라에서는 그대로'를 따로 정할 수 있습니다."
            ),
            "수정" to listOf(
                "볼륨 버튼 회전: 화면을 돌린 상태에서 볼륨 키를 길게 누르면 한 칸씩만 바뀌던 문제를 고쳤습니다.",
                "홈의 '주사율 고정'이 GOAT로 바꾸지 않았는데도 켜진 것으로 보이던 문제를 고쳤습니다.",
                "앱별 화면 배율: 값을 바꿔도 적용되지 않는 기기(One UI 9 폰 등)에서는 바로 알려 주고 '쓸 수 없음'으로 표시합니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.9",
        "2026-10-20",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.8",
        "2026-10-20",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.7",
        "2026-10-19",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.6",
        "2026-10-19",
        "전수 점검에서 찾은 문제들을 고쳤습니다.",
        listOf(
            "수정" to listOf(
                "홈의 '비정상 종료 기록' 카드가 이미 진단 파일로 보낸 기록 때문에 계속 뜨던 문제를 고쳤습니다. 새로 꺼진 기록이 있을 때만 뜹니다.",
                "문제 신고용 진단 파일을 만들 때 일부 기기에서 시스템 화면이 잠깐 다시 시작되던 문제를 고쳤습니다.",
                "기본 DPI로 되돌린 뒤에도 홈 카드에 예전 목표 값과 '적용되지 않았습니다'가 남던 문제를 고쳤습니다.",
                "자동 적용을 다시 켜면 다음 화면 전환을 기다리지 않고 바로 맞춥니다.",
                "시스템 설정에서 DPI를 여러 번 바꾸면 '외부에서 DPI가 변경됨' 카드가 처음 바뀐 값을 계속 보여 주던 문제를 고쳤습니다.",
                "크기 테스트: 화면이 하나인 기기에서는 접고 펼치는 안내 대신 이 화면 기준으로 보여 줍니다.",
                "흔들어서 화면 회전: 고급 설정을 펼칠 때 화면이 끝으로 튀지 않고 부드럽게 내려가며, 물방울 조절을 펼쳐도 버튼이 가려지지 않습니다.",
                "애니메이션 속도의 '기본으로 풀리면 되돌리기'가 GOAT가 멈춰 있던 사이에 풀린 값도 앱을 열 때 되돌립니다.",
                "필요 권한 목록에 볼륨 버튼 회전이 쓰는 접근성 서비스를 더했습니다.",
                "좁은 화면이나 큰 글자에서 버튼 글자가 두 줄로 접히거나 숫자와 단위가 갈라지던 곳을 고쳤습니다.",
                "기본 앱 정리에서 정리할 앱이 없을 때 빈 화면 대신 안내를 보여 줍니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.5",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.4",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.3",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.2",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.1",
        "2026-10-18",
        "앱이 꺼지던 문제 두 가지를 고쳤습니다.",
        listOf(
            "수정" to listOf(
                "재부팅 직후 잠금을 풀기 전에 GOAT가 꺼지던 문제를 고쳤습니다.",
                "자동 플렉스를 쓰는 중 Shizuku 연결이 끊긴 상태에서 화면을 끄면 GOAT가 꺼지던 문제를 고쳤습니다.",
                "볼륨 버튼 회전이 볼륨 키를 어떻게 처리했는지 진단 파일에 남깁니다."
            )
        )
    ),
    Release(
        "GOAT 1.17.0",
        "2026-10-18",
        "화면을 돌리면 볼륨 버튼 방향도 맞춰 주는 '볼륨 버튼 회전'을 더했습니다.",
        listOf(
            "추가" to listOf(
                "'볼륨 버튼 회전'(편의 기능): 화면을 돌려 볼륨 버튼이 위로 가면 아이패드처럼 오른쪽이 올리기, 왼쪽이 내리기가 됩니다.",
                "폴드 메인 화면처럼 방향이 반대인 화면을 위한 '반대 방향으로', 카메라 볼륨 셔터를 그대로 두는 '카메라에서는 그대로'를 고를 수 있습니다."
            )
        )
    ),
    Release(
        "GOAT 1.16.1",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.16.0",
        "2026-10-18",
        "애니메이션 속도가 기본값으로 풀리면 고른 값으로 되돌립니다.",
        listOf(
            "추가" to listOf(
                "애니메이션 속도에 '기본으로 풀리면 되돌리기'를 더했습니다. 개발자 옵션을 끄는 등으로 기본값으로 돌아가면 고른 값으로 다시 맞춥니다(기본 켬)."
            )
        )
    ),
    Release(
        "GOAT 1.15.3",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.15.2",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.15.1",
        "2026-10-18",
        "그림을 눌러 염소 아이콘을 고르고, 기본은 이전 아이콘입니다.",
        listOf(
            "변경" to listOf(
                "앱 설정 → 염소 아이콘을 아이콘 그림으로 고르고, 고른 쪽으로 방울이 옮겨 갑니다.",
                "처음 기본 아이콘을 이전 아이콘으로 바꿨습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.15.0",
        "2026-10-18",
        "염소 아이콘을 지금 그림과 이전 그림 가운데 고를 수 있습니다.",
        listOf(
            "추가" to listOf(
                "앱 설정 → 염소 아이콘에서 앱 아이콘과 로고를 지금 그림과 이전 그림 가운데 고를 수 있습니다."
            ),
            "알아 둘 점" to listOf(
                "이번 업데이트나 아이콘을 바꾼 뒤에는 홈 화면에 놓은 GOAT 아이콘을 다시 놓아야 할 수 있습니다."
            )
        )
    ),
    Release(
        "GOAT 1.14.4",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.14.3",
        "2026-10-18",
        "로고를 누를 때마다 표정이 한 번씩 바뀝니다.",
        listOf(
            "변경" to listOf(
                "로고를 누를 때마다 표정이 한 번씩 바뀌고, 바뀐 표정은 그대로 남습니다."
            )
        )
    ),
    Release(
        "GOAT 1.14.2",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.14.1",
        "2026-10-18",
        "로고를 누르면 표정이 한 번만 바뀝니다.",
        listOf(
            "변경" to listOf(
                "로고를 누르면 표정이 한 번 바뀐 뒤 그대로 남습니다. 연달아 눌러도 계속 바뀌지 않습니다."
            )
        )
    ),
    Release(
        "GOAT 1.14.0",
        "2026-10-18",
        "앱 아이콘과 로고를 새 염소 캐릭터로 바꿨습니다.",
        listOf(
            "변경" to listOf(
                "앱 아이콘과 로고를 새 염소 캐릭터 그림으로 바꿨습니다.",
                "로고는 열 때마다 다른 표정으로 나오고, 툭툭 치면 놀라거나 울거나 화를 냅니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.13.7",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.13.6",
        "2026-10-18",
        "테마 색이 부드럽게 바뀝니다.",
        listOf("변경" to listOf("잉크 색이나 라이트·다크 모드를 바꾸면 화면 색이 한 번에 바뀌지 않고 부드럽게 넘어갑니다."))
    ),
    Release(
        "GOAT 1.13.5",
        "2026-10-18",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.13.4",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.13.3",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.13.2",
        "2026-10-17",
        "로딩 표시와 숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "불러오는 동안 리퀴드 로딩 방울을 보여 주는 곳을 늘렸습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.13.1",
        "2026-10-17",
        "문제 신고 선택 창을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "문제 신고의 보낼 방법 선택 창을 앱의 물방울 메뉴로 바꿨습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.13.0",
        "2026-10-17",
        "문제 신고에서 진단 파일을 바로 공유할 수 있습니다.",
        listOf(
            "변경" to listOf(
                "문제 신고에서 '메일로 보내기'와 '파일 공유(메신저 등)' 중에서 고를 수 있습니다. 파일 공유를 고르면 진단 파일과 오늘 로그를 다른 앱으로 바로 보냅니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.12.1",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.12.0",
        "2026-10-17",
        "상단바 숨기기를 정식 기능으로 바꿨습니다.",
        listOf(
            "변경" to listOf(
                "상단바 숨기기의 '실험' 표시를 떼고 정식 기능으로 바꿨습니다.",
                "뒤로 가기를 써도 상단바가 잠깐 보였다가 자동으로 다시 숨겨집니다. 입력란을 누르면 키보드가 뜨고, 키보드를 닫으면 다시 숨겨집니다.",
                "Android 11 이상에서 키보드를 쓰는 동안과 설정 앱 등 일부 화면에서 상단바가 보이는 이유를 사용 방법에 적었습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.17",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.11.16",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.11.15",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.11.14",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.11.13",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.11.12",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf("변경" to listOf("숨은 기능을 다듬었습니다."))
    ),
    Release(
        "GOAT 1.11.11",
        "2026-10-17",
        "화면 용어를 실제로 흔히 쓰는 말로 바꿨습니다.",
        listOf(
            "변경" to listOf(
                "억지로 우리말로 바꾼 용어를 삼성·안드로이드 화면에서 쓰는 말로 되돌렸습니다(다운로드, 슬라이더, 애니메이션, 회전, 감지 등).",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.10",
        "2026-10-17",
        "화면 문구를 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "앱 전체의 화면 문구를 격식 있고 자연스러운 표현으로 다듬었습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.9",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.8",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.7",
        "2026-10-17",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.6",
        "2026-10-16",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.5",
        "2026-10-16",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.4",
        "2026-10-16",
        "전체 점검에서 찾은 문제를 고쳤습니다.",
        listOf(
            "변경" to listOf(
                "앱을 켜는 순간 Shizuku 연결 시점에 따라 가끔 앱이 닫히던 문제를 고쳤습니다.",
                "촬영음 강제 설정이 없는 기기에서 홈 카드가 '꺼 두기로 함'으로 보이던 문제를 고쳤습니다.",
                "흔들어서 자동으로 맞추기에서 [시작]을 누를 때 내용이 튀던 것을 고치고, 고급 설정·물방울 조절을 펼치면 펼친 내용이 보이게 했습니다.",
                "해상도 낮추기의 화소 비율이 1%p 작게 나오던 것을 바로잡았습니다.",
                "화면을 열 때 물방울 안에 다음 화면 글자가 비치던 것과 앱별 화면 배율 화면의 깜빡임을 고쳤습니다.",
                "권한 목록에 '다른 앱 위에 표시'를 더하고, 다크 모드의 권한 설정 완료 카드와 쓸 수 없는 스위치 표시를 다듬었습니다.",
                "상태 표시줄·주사율·잠자기 모드·애니메이션·앱별 화면 배율 도움말과 문구를 바로잡았습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.3",
        "2026-10-16",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.2",
        "2026-10-16",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.1",
        "2026-10-16",
        "상단바 숨기기 카드의 글자 간격을 맞췄습니다.",
        listOf(
            "변경" to listOf(
                "상단바 숨기기 카드의 설명과 주의 문구 사이 간격을 다른 카드와 같게 맞췄습니다."
            )
        )
    ),
    Release(
        "GOAT 1.11.0",
        "2026-10-16",
        "상단바를 숨길 수 있고, 새 기능에는 점이 찍힙니다.",
        listOf(
            "새 기능" to listOf(
                "상태 표시줄 → 상단바 숨기기(실험): 앱이 상단바 자리까지 씁니다. 키보드나 뒤로 가기를 쓰면 다시 보이고, 알림에서 다시 숨깁니다.",
                "새 기능이 들어온 메뉴와 카드에 점이 찍힙니다. 그 화면을 보고 나가면 사라집니다."
            ),
            "변경" to listOf(
                "'상태 표시줄 아이콘' 메뉴 이름을 '상태 표시줄'로 바꾸고, 상단바 숨기기·아이콘 숨기기·초록 점을 카드로 나눴습니다.",
                "사이드바 메뉴 순서를 정리했습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.10.6",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.10.5",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.10.4",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.10.3",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.10.2",
        "2026-10-15",
        "갤럭시 테마 색 고르기를 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "팔레트 색 고르기를 가운데에 놓고, 고른 색 뒤에 물방울이 따라 움직이게 했습니다.",
                "갤럭시 테마일 때 염소 아이콘 상자도 고른 색을 따릅니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.10.1",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.10.0",
        "2026-10-15",
        "잉크 색을 갤럭시 색상 팔레트에서 고를 수 있습니다.",
        listOf(
            "새 기능" to listOf(
                "앱 설정 → 잉크 색에서 [갤럭시 테마]를 고르면, 색상 팔레트의 강조색 세 가지를 진하게·중간 두 단계로 골라 쓸 수 있습니다."
            ),
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.9.3",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.9.2",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.9.1",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.9.0",
        "2026-10-15",
        "꺼진 버튼을 누르면 왜 쓸 수 없는지 알려 줍니다.",
        listOf(
            "새 기능" to listOf(
                "꺼진 버튼을 누르면 쓸 수 없는 이유와 켜는 방법을 알려 줍니다(Shizuku 연결, 권한, 되돌릴 설정 없음 등)."
            ),
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.16",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.15",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.14",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.13",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.12",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.11",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.10",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.9",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.8",
        "2026-10-15",
        "앱을 21.8MB에서 3.7MB로 가볍게 만들고, 전체 점검에서 찾은 문제를 고쳤습니다.",
        listOf(
            "변경" to listOf(
                "앱 크기를 21.8MB에서 3.7MB로 줄였고, 앱이 조금 더 빨리 열리게 했습니다.",
                "화면이 하나인 휴대폰에서 다른 설정으로 DPI를 바꾸면 되돌리지 않고 어떻게 할지 묻게 했습니다.",
                "해상도를 바꿀 때 DPI가 다른 화면 값으로 잘못 맞춰지던 문제를 고쳤습니다.",
                "다크 모드에서 '권한 설정' 제목이 잘 보이게 고쳤습니다.",
                "잠자기 모드 스위치가 누르는 즉시 움직이게 하고, 상태 문구를 알기 쉽게 바꿨습니다.",
                "홈 기능 카드를 TalkBack으로도 누를 수 있게 했고, 메뉴·탭·시트 애니메이션을 다듬었습니다.",
                "해상도 카드 상태, 앱 설치 권한 표시, 업데이트 확인 실패 문구, 도움말 문구를 바로잡았습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.7",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.6",
        "2026-10-15",
        "홈 화면 기능 카드의 테두리를 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "홈 화면에서 꺼진 기능 카드의 테두리도 켜진 카드처럼 두껍게 바꿨습니다.",
                "켜진 기능 카드의 테두리 색을 조금 연하게 바꿨습니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.5",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.4",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.3",
        "2026-10-15",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.2",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.1",
        "2026-10-14",
        "상태 표시줄 아이콘 화면을 정리했습니다.",
        listOf(
            "변경" to listOf(
                "마이크·카메라 사용 표시 숨기기를 다른 아이콘과 같은 목록에 넣고, [처음대로]를 맨 아래로 옮겼습니다. [처음대로]는 초록 점도 함께 되돌립니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.8.0",
        "2026-10-14",
        "상태 표시줄 아이콘 숨기기와 비행기 모드 무선이 정식 기능이 되었습니다.",
        listOf(
            "기능" to listOf(
                "상태 표시줄 아이콘: 알람·진동·블루투스·NFC 등 고른 아이콘을 상태 표시줄에서 숨깁니다. 사이드바 '화면 표시'와 홈에서 바로 들어갈 수 있습니다.",
                "마이크·카메라 사용 표시(초록 점) 숨기기는 Android 13 이하에서만 켤 수 있습니다. 그보다 높은 버전은 시스템이 막아 두어 스위치가 잠깁니다.",
                "비행기 모드 무선: 비행기 모드를 켜도 고른 무선(와이파이·블루투스·NFC)은 끄지 않고 그대로 둡니다. 사이드바 '편의 기능'과 홈에 있습니다.",
                "두 기능 모두 점 세 개 메뉴에 사용 방법과 권한 설정 안내가 있습니다."
            ),
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.16",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.15",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.14",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.13",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.12",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.11",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.10",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.9",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.8",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.7",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.6",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.5",
        "2026-10-14",
        "업데이트를 다운로드할 때 진행 통의 물결이 더 잔잔하게 차오릅니다.",
        listOf(
            "변경" to listOf(
                "업데이트 진행 통의 물결과 물방울이 덜 요란하게 움직입니다.",
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.4",
        "2026-10-14",
        "숨은 기능을 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.3",
        "2026-10-14",
        "업데이트를 다운로드하는 동안 진행 통 가운데에 퍼센트를 보여 줍니다.",
        listOf(
            "업데이트" to listOf(
                "다운로드하는 동안 물이 차오르는 통 가운데에 퍼센트를 크게 보여 줍니다. 물이 덮은 부분은 글자색이 바뀌어 잘 읽힙니다."
            ),
            "변경" to listOf(
                "숨은 기능의 시험 항목을 다듬었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.2",
        "2026-10-14",
        "숨은 기능을 더했습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능에 시험 항목을 더했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.1",
        "2026-10-14",
        "모든 화면을 다크 모드·좁은 화면·큰 글자로 점검해 다듬고, 흔들어서 화면 회전 메뉴를 정리했습니다.",
        listOf(
            "화면" to listOf(
                "다크 모드에서 꺼진 스위치와 선이 바탕에 묻혀 흰 점만 보이던 것을 고쳤습니다.",
                "좁은 화면에서 '외부 화면'처럼 이름이 두 줄로 접히던 정보 줄을 고쳤습니다."
            ),
            "흔들어서 화면 회전" to listOf(
                "'빠른 회전'과 '큰 화면에서만 회전'을 '회전할 때' 한 카드로 모았습니다. 고급 설정에는 흔들기를 감지하는 세부값(횟수·속도·손목 회전·탭 무시)만 남겼습니다."
            )
        )
    ),
    Release(
        "GOAT 1.7.0",
        "2026-10-14",
        "처음 쓰는 사람도 따라 할 수 있게 첫 실행 안내를 새로 만들었습니다.",
        listOf(
            "첫 실행 안내" to listOf(
                "권한 설정 안내 맨 앞에 '개발자 옵션 켜기'를 넣었습니다. 빌드 번호를 7번 누르는 그림과 휴대전화 정보 바로 가기를 보여 주고, 켜고 돌아오면 자동으로 체크합니다.",
                "단계마다 '설정 › 개발자 옵션 › 디버깅 › 무선 디버깅'처럼 어디로 들어가는지 위치를 보여 줍니다.",
                "처음 켰을 때 권한이 없으면 안내 창이 한 번 자동으로 열리고, 홈에 '시작하기' 카드가 생깁니다. '필요'라고 표시된 상태 알약을 눌러도 안내가 열립니다.",
                "설정 화면에서 할 일을 마치고 뒤로 가기를 누르면 GOAT로 돌아옵니다.",
                "순서 설명(①②③)은 줄마다 살짝 띄워 읽기 쉽게 했습니다.",
                "Shizuku 방식에서는 PC 그림을 보여 주지 않고, 무선 디버깅에 필요한 Wi-Fi 안내와 Wi-Fi 설정 바로 가기를 더했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.6.0",
        "2026-10-14",
        "업데이트를 마친 뒤 GOAT가 다시 열리고, 설치 실패 이유를 한국어로 알려 줍니다. 배터리와 화면 읽기도 다듬었습니다.",
        listOf(
            "업데이트" to listOf(
                "Shizuku로 업데이트하면 설치가 끝난 뒤 GOAT가 자동으로 다시 열립니다.",
                "시스템 설치 창으로 업데이트하면 끝난 뒤 '업데이트했습니다 · 눌러서 열기' 알림을 띄웁니다.",
                "설치에 실패하면 이유와 해결 방법(서명이 다름·저장 공간 부족·보안 기능 차단·취소 등)을 한국어로 보여 줍니다."
            ),
            "배터리" to listOf(
                "움직일 것이 없을 때는 업데이트 그림을 다시 그리지 않습니다. 앱 설정을 열어 두어도 화면을 계속 그리지 않습니다."
            ),
            "화면 읽기" to listOf(
                "TalkBack이 모든 스위치를 옆 제목으로 읽어 줍니다."
            )
        )
    ),
    Release(
        "GOAT 1.5.1",
        "2026-10-14",
        "좁은 화면에서도 보기 좋게 다듬고, 탭 전환과 업데이트에 리퀴드 애니메이션을 더했습니다.",
        listOf(
            "화면" to listOf(
                "좁은 화면·큰 글자에서 모든 화면을 다듬었습니다. 한국어는 띄어쓰기 단위로만 줄이 바뀌어 '다.' 같은 한 글자가 다음 줄로 넘어가지 않습니다.",
                "좁은 화면에서는 홈 머리를 두 줄로 나누고, 상태 알약이 세로로 찌그러지지 않게 다음 줄로 넘깁니다. 다크 모드의 염소 로고 상자가 바탕에 묻히지 않게 했습니다.",
                "홈의 전체·활성화·비활성화를 바꾸면 타일이 물처럼 흘러 자리를 옮기고, 새 타일은 방울처럼 차례로 맺힙니다."
            ),
            "업데이트" to listOf(
                "업데이트 확인·최신·새 버전·다운로드·설치·실패마다 방울 애니메이션이 이어집니다. 다운로드하는 동안에는 받은 양만큼 물이 차오르고 속도에 따라 출렁이며, 받은 크기와 속도를 보여 줍니다."
            )
        )
    ),
    Release(
        "GOAT 1.5.0",
        "2026-10-14",
        "잉크 색을 부드러운 회색으로 바꾸고, 갤럭시 테마 색을 따라가는 옵션을 더했습니다.",
        listOf(
            "화면" to listOf(
                "기본 잉크 색(방울·선택 표시·버튼)을 #151515에서 부드럽고 따뜻한 회색(#3D3833)으로 바꿨습니다. 염소 로고 상자도 같은 색을 따릅니다."
            ),
            "앱 설정" to listOf(
                "'잉크 색'을 더했습니다. [갤럭시 테마]를 고르면 색상 팔레트의 가장 진한 색(다크 모드는 가장 밝은 색)을 쓰고, 배경화면·팔레트를 바꾸면 따라 바뀝니다."
            )
        )
    ),
    Release(
        "GOAT 1.4.9",
        "2026-10-13",
        "숨은 기능을 정리하고 다듬었습니다.",
        listOf(
            "변경" to listOf(
                "숨은 기능의 메뉴와 화면을 정리했습니다."
            )
        )
    ),
    Release(
        "GOAT 1.4.8",
        "2026-10-13",
        "폴드를 펼쳤을 때 보기 전환이 깨지던 문제를 고치고, 소스 코드를 Android 기준에 맞게 정리했습니다.",
        listOf(
            "고침" to listOf(
                "폴드를 펼치거나 화면 폭이 바뀌면 홈 보기 전환(전체·활성화·비활성화)의 방울이 옆 칸까지 덮던 문제를 고쳤습니다."
            ),
            "정리" to listOf(
                "소스 코드를 Android 공식 Kotlin 스타일에 맞게 정리하고 Android lint 경고를 줄였습니다. 동작은 바뀌지 않습니다."
            )
        )
    ),
    Release(
        "GOAT 1.4.7",
        "2026-10-13",
        "흔들어서 화면 회전에 빠른 회전을 더하고, 민감도를 100단계까지 늘렸습니다.",
        listOf(
            "흔들어서 화면 회전" to listOf(
                "'빠른 회전'을 더했습니다(기본 켬). 시스템 자동 회전을 기다리지 않고 센서로 든 방향을 바로 계산해 회전하며, 방향이 애매하면 시스템에 맡깁니다.",
                "민감도를 1~100으로 늘렸습니다. 1~30은 예전과 같은 느낌이고, 31~100은 더 살짝 흔들어도 회전하는 구간입니다."
            ),
            "화면" to listOf(
                "화면을 덮는 사이드바에서는 메뉴를 고를 때 방울 이동 애니메이션 없이 바로 화면이 바뀝니다. 늘 펼쳐진 사이드바(태블릿·폴드 내부 화면)는 그대로입니다."
            )
        )
    ),
    Release(
        "GOAT 1.4.6",
        "2026-10-13",
        "흔들기 진동을 더 세게 다듬고, UI 애니메이션 속도 조절과 이어지는 사이드바 전환을 더했습니다.",
        listOf(
            "흔들어서 화면 회전" to listOf(
                "진동 세기 7~10단계를 모두 모터 최대 세기로 맞추고 길이(16·22·30·45ms)로 세기를 나눴습니다. 8단계가 9단계보다 크게 약하던 차이를 없앴습니다."
            ),
            "앱 설정" to listOf(
                "'UI 애니메이션 속도'(50~200%)를 더했습니다. 물방울 UI와 화면 전환이 함께 빨라지거나 느려집니다."
            ),
            "화면" to listOf(
                "사이드바에서 기능을 고르면 기다리지 않고 누른 자리에서 새 화면이 번지며, 사이드바도 동시에 닫힙니다.",
                "앱 정보와 사이드바의 로고를 홈과 같은 둥근 리퀴드 상자로 맞췄습니다. 가만히 있어도 가끔 출렁입니다.",
                "변경 기록의 버전 카드를 누를 때 나오는 물결이 카드 끝까지 차도록 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.4.5",
        "2026-10-13",
        "홈 보기를 전체·활성화·비활성화 세 가지로 나눴습니다.",
        listOf(
            "홈" to listOf(
                "홈 보기 전환을 '전체 / 활성화 / 비활성화'로 나눴습니다. 활성화는 켜진 기능만, 비활성화는 꺼진 기능만 보여 줍니다. 1.4.4에서 '켜진 기능만'을 골라 두었다면 활성화로 이어집니다.",
                "보기 전환을 화면 폭 전체로 넓히고, 전환 아래 여백을 위쪽과 같게 맞췄습니다."
            )
        )
    ),
    Release(
        "GOAT 1.4.4",
        "2026-10-13",
        "홈 머리를 한눈에 보는 요약으로 새로 만들고, 켜진 기능만 모아 보는 보기를 더했습니다.",
        listOf(
            "홈" to listOf(
                "홈 머리를 카드 없이 바탕 위에 놓는 요약으로 바꿨습니다. 켜진 기능 수를 한 문장과 비율 고리로 보여 주고, 권한·Shizuku 상태는 알약으로 보여 줍니다.",
                "홈 머리 왼쪽에 리퀴드 로고를 넣었습니다. 누르거나 끌면 물방울처럼 출렁이고, 가만히 있어도 가끔 표면장력으로 살짝 일렁입니다.",
                "기능 타일 위에 '전체 / 켜진 기능만' 보기 전환을 넣었습니다. 고른 보기는 다음에도 그대로 열립니다."
            ),
            "앱 정보" to listOf(
                "빽빽하던 소개 문단을 머리말 한 줄과 짧은 특징 세 줄로 바꿨습니다."
            )
        )
    ),
    Release(
        "GOAT 1.4.3",
        "2026-10-13",
        "Shizuku 무선 디버깅 끄기 옵션을 앱 설정으로 옮기고, Shizuku가 멈추는 기기를 자동으로 감지하게 했습니다.",
        listOf(
            "앱 설정" to listOf(
                "'Shizuku가 켜지면 무선 디버깅 끄기' 옵션을 앱별 화면 배율 화면에서 앱 설정으로 옮겼습니다.",
                "일부 기기는 무선 디버깅을 끄면 Shizuku도 멈춘다는 점을 설명에 적었습니다.",
                "무선 디버깅을 끈 뒤 Shizuku가 멈추면 무선 디버깅을 다시 켜고 이 옵션을 스스로 끈 다음, 앱 설정에 알려 줍니다. 멈춘 Shizuku는 한 번 다시 시작해 주십시오."
            )
        )
    ),
    Release(
        "GOAT 1.4.2",
        "2026-10-13",
        "핫스팟 제한 우회 기능을 뺐고, 다크 모드에서 라디오 버튼이 잘 보이게 했습니다.",
        listOf(
            "변경" to listOf(
                "핫스팟 제한 우회 기능과 사이드바의 실험실 묶음을 앱에서 뺐습니다. 이미 추가한 'GOAT 테더링' APN은 설정 → 연결 → 모바일 네트워크 → 액세스 포인트 이름에서 지우거나, 모바일 네트워크 설정 초기화로 되돌릴 수 있습니다.",
                "다크 모드에서 고르지 않은 라디오 버튼의 동그라미가 바탕에 묻히던 것을 잘 보이게 고쳤습니다."
            )
        )
    ),
    Release(
        "GOAT 1.4.0",
        "2026-10-13",
        "핫스팟 제한 우회를 실험실로 옮기고, 초보자도 버튼 하나로 쓰고 언제든 되돌릴 수 있게 다시 만들었습니다.",
        listOf(
            "실험실" to listOf(
                "사이드바에 '실험실' 묶음을 만들고 핫스팟 제한 우회를 옮겼습니다. 기기·통신사마다 결과가 다를 수 있는 기능을 모읍니다.",
                "[제한 풀기] 버튼 하나로 테더링 APN을 추가하고, 끝나면 핫스팟 설정을 바로 엽니다.",
                "지금 쓰는 APN을 여러 경로(데이터 유심의 기본 APN, 통신사 APN 목록, 국내 통신사 기본값)로 찾고, 실패하면 이유를 화면에 보여 줍니다.",
                "자동 추가가 막힌 기기에서는 ①~⑤ 순서대로 따라 하는 직접 하기 안내가 나타납니다.",
                "되돌리기: [원래대로]는 GOAT 테더링 APN만 지우고, [APN 전체 기본값으로]는 APN 목록 전체를 통신사 기본값으로 되돌립니다. 언제든 화면에 보입니다."
            )
        )
    ),
    Release(
        "GOAT 1.3.7",
        "2026-10-13",
        "핫스팟 제한 우회를 더했습니다(처음 쓸 때 경고에 동의해야 합니다).",
        listOf(
            "새 기능" to listOf(
                "핫스팟 제한 우회: 지금 쓰는 인터넷 APN과 같은 값에 유형만 dun인 'GOAT 테더링' APN을 더해 핫스팟이 일반 데이터 경로를 쓰게 합니다(Shizuku).",
                "자동 추가가 막힌 기기에서는 숨겨진 APN 추가 화면을 열고 이름·APN·전각 ｄｕｎ을 복사해 넣게 안내합니다. 추가한 APN은 언제든 지울 수 있습니다.",
                "통신사 약관 위반 소지와 책임을 처음에 알리고, 동의해야 추가 버튼이 나타납니다."
            )
        )
    ),
    Release(
        "GOAT 1.3.6",
        "2026-10-12",
        "삼성 글꼴 스타일(기기 글꼴)이 앱에도 적용되게 하고, 글자를 아주 조금 더 줄였습니다.",
        listOf(
            "화면" to listOf(
                "설정 → 디스플레이 → 글꼴 스타일에서 고른 글꼴(다운로드한 글꼴 포함)이 GOAT 화면에도 적용됩니다. 굵은 글씨도 같은 글꼴의 굵은 굵기로 나옵니다.",
                "앱 전체 글자 크기를 아주 조금 더 줄였습니다."
            )
        )
    ),
    Release(
        "GOAT 1.3.5",
        "2026-10-12",
        "앱 전체의 간격을 하나의 규칙표로 맞추고, 글자를 조금 작게 했습니다.",
        listOf(
            "화면" to listOf(
                "간격 규칙표를 만들어 모든 화면에 적용했습니다. 글과 조작(슬라이더·칩·버튼·그림) 사이는 위아래 모두 같은 간격, 다음 설정 묶음 앞은 한 단계 넓은 간격, 제목과 설명·설명 문단 사이는 줄 간격만 둡니다.",
                "슬라이더·칩 바로 아래 설명이 붙어 보이던 곳(앱별 화면 배율 홈 아이콘 크기 등)을 모두 고쳤습니다.",
                "글자와 버튼에 따로 붙어 있던 위쪽 여백을 없애고 같은 간격 값으로 바꿨습니다. 이 규칙은 테스트로 검사합니다.",
                "앱 전체 글자 크기를 조금 줄였습니다(시스템 글자 크기 설정은 그대로 따릅니다)."
            )
        )
    ),
    Release(
        "GOAT 1.3.4",
        "2026-10-12",
        "변경 기록을 판별로 접고 펴게 하고, 누르는 줄 목록의 위아래 여백을 다른 카드와 맞췄습니다.",
        listOf(
            "화면" to listOf(
                "변경 기록: 판마다 접고 펴는 아코디언으로 바꾸고, 처음에는 가장 최근 판만 펼쳐 둡니다.",
                "누르는 줄 목록(앱 설정 정보, 해상도·주사율 고르기)의 위아래 여백이 다른 카드보다 넓던 것을 같은 규칙으로 맞췄습니다."
            )
        )
    ),
    Release(
        "GOAT 1.3.3",
        "2026-10-12",
        "UI 유연성과 햅틱 세기의 기본값을 조정하고, UI 유연성이 모든 리퀴드 요소에 적용되게 했습니다.",
        listOf(
            "앱 설정" to listOf(
                "UI 유연성과 햅틱 세기: 예전 75%를 새 100%(기본값)로 삼고, 슬라이더는 0~200%로 넓혔습니다. 이미 바꿔 둔 값은 같은 느낌이 되도록 새 눈금으로 옮깁니다.",
                "UI 유연성이 라디오 버튼, 자동 맞추기의 흔들림 점, 누를 수 없는 버튼의 흔들림까지 모든 리퀴드 요소에 적용됩니다.",
                "정보 항목(앱 정보·변경 기록·필요 권한)을 제목과 세부 내용 두 줄로 보여 줍니다.",
                "새 버전 확인을 홈으로 돌아올 때도(30분에 한 번) 하고, 새 버전이 있으면 홈 맨 위에 업데이트 카드를 띄웁니다.",
                "기록 파일 남기기의 설명을 다듬었습니다."
            ),
            "화면" to listOf(
                "라디오(해상도·주사율 고르기)를 리퀴드 엔진으로 바꿨습니다. 고른 방울이 다음 칸으로 늘어나며 끌려가고 꼬리가 뒤따라 합쳐진 뒤 한 번 출렁입니다.",
                "홈 타일 칸 수를 기능 이름이 한 줄에 다 보이는 폭에 맞춰 정합니다(펼친 폴드에서는 두 칸).",
                "홈에서 꺼진 기능은 아이콘을 살짝 연하게 보여 주고, 화면 제목줄에 메뉴 아이콘을 넣었습니다.",
                "사이드바의 앱 설정도 다른 메뉴처럼 고르면 검은 방울이 옮겨 갑니다.",
                "슬라이더: 값 글자 폭과 상관없이 트랙 폭을 모두 같게 하고, 위쪽 여백을 줄였습니다. 화면을 세로로 스크롤할 때는 슬라이더가 바뀌지 않습니다.",
                "글 간격 규칙을 정했습니다. 설명 줄 간격은 제목과 설명 사이보다 좁고, 같은 설명 문단 사이에는 따로 띄우지 않습니다."
            )
        )
    ),
    Release(
        "GOAT 1.3.2",
        "2026-10-12",
        "UI 탄성을 UI 유연성으로 바꾸고, 줄이면 속도는 그대로 두고 출렁임만 줄도록 고쳤습니다.",
        listOf(
            "앱 설정" to listOf(
                "UI 유연성(이전 이름 UI 탄성): 줄여도 움직이는 속도는 그대로이고, 모양이 단단해져 출렁임만 줄어듭니다. 0%면 딱딱하게 움직입니다.",
                "앱 설정을 '설정'(업데이트·UI 유연성·햅틱 세기·기록 파일)과 '정보'(앱 정보·변경 기록·필요 권한)로 나눴습니다.",
                "필요 권한 안내에 인터넷(업데이트 확인용) 사용을 바르게 적었습니다."
            )
        )
    ),
    Release(
        "GOAT 1.3.1",
        "2026-10-12",
        "앱 설정 화면을 만들고 UI 탄성과 햅틱 세기를 조절할 수 있게 했습니다.",
        listOf(
            "앱 설정" to listOf(
                "사이드바 맨 아래 '앱 정보'를 '앱 설정'으로 바꿨습니다. 앱 정보, 업데이트 확인, UI 탄성, 햅틱 세기, 기록 파일 남기기를 한곳에 모았습니다.",
                "UI 탄성: 스위치·카드·메뉴·사이드바가 움직인 뒤 출렁이는 정도를 0%(바로 멈춤)부터 150%까지 조절합니다.",
                "햅틱 세기: 누르고 켜고 고를 때의 진동을 0%(끔)부터 150%까지 조절합니다. 기기의 터치 진동 설정도 따릅니다.",
                "기록 파일 남기기는 홈 맨 아래에서 앱 설정으로 옮겼습니다."
            )
        )
    ),
    Release(
        "GOAT 1.3",
        "2026-10-12",
        "앱 안에서 바로 업데이트하고, 홈 타일을 한눈에 보기 쉽게 정리했습니다.",
        listOf(
            "새 기능" to listOf(
                "앱 안 업데이트: 홈을 열면 GitHub 릴리스에서 새 버전을 확인하고, 있으면 홈 위쪽에 [지금 업데이트]를 띄웁니다. 앱 정보에서도 직접 확인할 수 있습니다.",
                "Shizuku가 연결되어 있으면 묻지 않고 바로 설치하고, 없으면 시스템 설치 창으로 설치합니다. 다운로드한 파일은 크기와 SHA-256이 릴리스와 같을 때만 설치합니다."
            ),
            "홈" to listOf(
                "타일의 기능 이름과 지금 상태를 아이콘 오른쪽에 한 줄씩 두고, 칸보다 긴 글은 천천히 흘러가며 보여 줍니다.",
                "켜짐 알약을 빼고 굵은 테두리로만 켜짐을 표시해, 타일의 빈칸을 없애고 높이를 모두 맞췄습니다."
            ),
            "권한" to listOf(
                "업데이트 확인과 다운로드를 위해 인터넷 권한을, Shizuku가 없을 때 설치 창을 띄우기 위해 앱 설치 권한을 더했습니다. 그 밖의 통신은 하지 않습니다."
            )
        )
    ),
    Release(
        "GOAT 1.2",
        "2026-10-12",
        "잠자기 모드 끄기를 더하고, 작동 기록 파일은 기본으로 남기지 않습니다.",
        listOf(
            "새 기능" to listOf(
                "잠자기 모드 끄기: 화면이 꺼진 동안 앱 동작을 몰아서 늦추는 잠자기 모드(Doze)를 꺼서 알림이 늦게 오지 않게 합니다. " +
                    "'adb shell dumpsys deviceidle disable'과 같은 방법이며, 재부팅하면 다시 켜지는 설정이므로 부팅마다 Shizuku가 연결될 때 다시 끕니다(Shizuku)."
            ),
            "기록 파일" to listOf(
                "기록 파일 남기기: 홈 맨 아래에 스위치를 두고 기본값을 끔으로 두었습니다. 끄면 다운로드 폴더에 작동 기록 파일을 만들지 않습니다.",
                "기기에 따라 작동 기록 파일이 '(1)'·'(2)'처럼 번호를 붙여 계속 새로 생기던 문제를 고쳤습니다(새 파일은 하루 한 번만 만듭니다)."
            )
        )
    ),
    Release(
        "GOAT 1.1",
        "2026-10-12",
        "FoldFit 1.0에서 이름을 바꾸고 갤럭시 도구 모음으로 넓혔습니다.",
        listOf(
            "이름과 모습" to listOf(
                "앱 이름을 FoldFit에서 GOAT(Galaxy Optimization Advanced Tool)로 바꾸고, 염소 아이콘을 새로 그렸습니다.",
                "앱 ID가 바뀌어(com.labok.goat) FoldFit과 다른 앱으로 설치됩니다.",
                "홈 화면: 모든 기능의 켜짐·꺼짐과 지금 상태를 리퀴드 카드로 한눈에 보고, 켜진 기능은 굵은 테두리로 표시합니다.",
                "사이드바를 홈·화면 배율·화면 표시·편의 기능·시스템으로 묶고, 폴드 내부 화면·태블릿에서는 늘 펼쳐 둡니다.",
                "모든 기능 화면을 소개 → 권한 → 주 조작 → 세부 옵션 → 고급 설정 → 주의 순서로 맞추고, 사용 방법 순서도 통일했습니다.",
                "홈 카드 높이를 모두 같게 맞추고, 켜진 기능 카드가 처음 나타날 때 동그랗게 부풀었다 터지던 문제를 고쳤습니다.",
                "사이드바나 팝업이 열리면 뒤 화면을 흐리고, 덮개는 반투명 유리처럼 비치게 했습니다.",
                "앱 목록 등을 불러오는 동안 리퀴드 로딩 방울을 보여 주고, 점 세 개 메뉴의 '초기화'는 구분선으로 떼어 두었습니다.",
                "염소 아이콘을 누르면 찡그리고, 계속 누르면 그렁그렁 우는 얼굴과 화난 얼굴이 번갈아 나옵니다.",
                "스위치·슬라이더·메뉴·사이드바·카드를 연체 물리 물방울(리퀴드)로 다시 만들었습니다.",
                "모든 사용 방법에 움직이는 그림을 넣었고, 카드 간격·여백을 한 기준으로 맞췄습니다.",
                "슬라이더: 누른 채 0.75초 동안 움직이지 않으면 리퀴드 확대 패널이 열려 앞뒤 10칸을 세밀하게 고르고, 손을 뗄 때 값이 밀리지 않습니다.",
                "누를 때마다 시스템 터치 진동을 따르는 촉각 피드백을 줍니다."
            ),
            "새 기능" to listOf(
                "앱별 화면 배율 설정: 앱마다 화면 배율을 따로 정하고, 알림창에서 지금 앱의 배율을 바로 바꿉니다(One UI 9 이상, Shizuku).",
                "흔들어서 화면 회전: 평소에는 화면 회전을 잠가 두고, 기기를 흔들 때에만 현재 방향으로 회전한 뒤 다시 잠급니다. 민감도·고급 설정(큰 화면에서만 포함)·자동 맞추기·흔든 리듬 진동을 지원합니다. 자동 맞추기의 물방울은 흔들림·충격이 감지되면 튀고, 물의 양·점도·표면장력·흩어짐 등을 슬라이더로 바꿉니다.",
                "카메라 촬영음 끄기: 국내 모델의 강제 촬영음을 끄고, 업데이트로 다시 켜지면 자동으로 다시 끕니다.",
                "애니메이션 속도: 창·화면 전환·애니메이터 속도를 한 번에 또는 하나씩 바꿉니다.",
                "기본 앱 정리: 쓰지 않는 기본 앱을 지우지 않고 꺼 두고, 언제든 다시 켭니다.",
                "홈 화면 아이콘 크기: 홈 화면 앱에만 배율을 걸어 홈 화면 아이콘·글자만 작게(크게) 합니다.",
                "주사율 고정: 항상 최고 주사율 또는 60Hz 절전으로 고정하고, 지금 화면 주사율을 실시간으로 봅니다(Shizuku).",
                "해상도 낮추기: 글자·아이콘 크기는 그대로 두고 해상도만 낮추며, 15초 안에 확인하지 않으면 원래대로 돌아갑니다(폴드 제외).",
                "앱 다크 모드 강제: 다크 모드가 없는 앱도 시스템이 어둡게 그리게 합니다. 켜면 시스템 다크 모드도 함께 켜고, 끄면 원래대로 되돌립니다. 일부 앱에서 생길 수 있는 화면 오류를 미리 안내합니다(Shizuku).",
                "GOS 끄기: 게임 중 성능을 조절하는 게임 최적화 서비스를 끄고, 재부팅 뒤 다시 켜지면 다시 끕니다(Shizuku)."
            ),
            "연결과 권한" to listOf(
                "Shizuku로 PC 없이 시스템 설정 권한을 받습니다. 연결 방법은 Shizuku·PC 무선·PC 유선 중에서 고르고, 단계별 그림 안내를 따릅니다.",
                "Shizuku가 켜지면 무선 디버깅을 자동으로 끄는 옵션을 넣었습니다.",
                "필요 권한 목록에 Shizuku·진동 권한을 더하고, 접근성 권한과 인터넷 권한은 쓰지 않습니다."
            ),
            "고급 화면 배율 설정" to listOf(
                "메뉴 이름을 '화면 크기 맞추기'에서 '고급 화면 배율 설정'으로 바꿨습니다.",
                "표시 크기는 슬라이더로 값만 고르고 [적용]을 눌러야 반영됩니다.",
                "처음 설치해 저장된 값이 없을 때 [적용] 버튼이 나오지 않던 문제를 고쳤습니다.",
                "DPI를 120부터 이 기기 화면에 맞는 최댓값(짧은 변 320dp 기준)까지 1 단위로 고릅니다. 태블릿처럼 큰 화면도 넓게 쓸 수 있습니다.",
                "폴드가 아닌 기기에서는 DPI 하나만 정하고, 두 화면 맞추기(내부 화면 보정·크기 테스트·접기 감시)는 숨깁니다."
            ),
            "알림·문제 신고·로그" to listOf(
                "GOAT 알림은 하나만 띄우고, 제목은 기능 이름·내용은 한 줄로 정리했습니다. 알림 아이콘도 염소로 바꿨습니다.",
                "문제 신고는 메일 앱을 바로 열고, 진단 파일과 오늘 로그를 첨부합니다.",
                "설정을 바꿀 때마다 로그에 남기고, 로그 파일이 기록마다 새로 생기던 문제를 고쳤습니다(다운로드/GOAT)."
            )
        )
    ),
    Release(
        "FoldFit 1.0",
        "2026-10-10",
        "첫 공개 판.",
        listOf(
            "기능" to listOf(
                "폴드 외부·내부 화면의 DPI를 두 화면의 PPI로 계산해 같은 크기로 맞추고, 재부팅·접기/펼치기 뒤 다시 적용합니다.",
                "다른 설정에서 DPI가 바뀌면 그 값을 기준으로 할지 복원할지 묻습니다. 크기 테스트·PC 권한 안내·문제 신고를 지원합니다."
            )
        )
    )
)

/**
 * 변경 기록(앱 설정 → 정보): 판마다 접고 펴는 아코디언. 머리에는 판 이름·날짜·한 줄 요약, 펼치면 묶음별 바뀐 점.
 * 처음에는 가장 최근 판만 펼쳐 둔다.
 */
@Composable
internal fun ChangelogSheet() {
    SheetColumn(title = Copy.INFO_CHANGELOG) {
        CHANGELOG.forEachIndexed { i, r ->
            if (i > 0) Spacer(Modifier.height(Gap.Card))
            ReleaseCard(r, initiallyOpen = i == 0)
        }
    }
}

/** 판 하나(아코디언 한 칸). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReleaseCard(r: Release, initiallyOpen: Boolean) {
    val c = LocalLiquid.current
    // 앱이 한국어가 아니면 영어판이 있는 판은 영어로 보인다
    val english = LocalConfiguration.current.locales[0].language != "ko"
    val summary = if (english) r.en?.summary ?: r.summary else r.summary
    val sections = if (english) r.en?.sections ?: r.sections else r.sections
    var open by remember { mutableStateOf(initiallyOpen) }
    // 펼친 내용이 화면 아래로 숨지 않게, 펼침이 끝날 무렵 카드 전체가 보이도록 목록을 굴린다
    val bring = remember { BringIntoViewRequester() }
    var touched by remember { mutableStateOf(false) }
    LaunchedEffect(open) {
        if (open && touched) {
            delay(320)
            bring.bringIntoView()
        }
    }
    // 누름 물결이 카드 가장자리까지 꽉 차도록 카드 안쪽 여백을 없애고, 여백은 머리 줄·본문이 각자 갖는다
    GlassCard(modifier = Modifier.bringIntoViewRequester(bring), padding = Gap.Flush) {
        Row(
            Modifier.fillMaxWidth().clickable {
                touched = true
                open = !open
            }.padding(Gap.CardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = Space.Inline)) {
                CardTitle("${r.version} · ${r.date}")
                Text(summary, color = c.muted, style = MaterialTheme.typography.bodySmall)
            }
            ExpandChevron(open)
        }
        LiquidExpand(open) {
            Column(Modifier.padding(start = Gap.CardPadding, end = Gap.CardPadding, bottom = Gap.CardPadding)) {
                sections.forEachIndexed { i, (title, items) ->
                    // 첫 묶음은 머리 줄의 아래 여백이 위 간격을 대신한다
                    if (i > 0) Spacer(Modifier.height(Gap.Item))
                    Text(title, fontWeight = FontWeight.SemiBold, color = c.ink, style = MaterialTheme.typography.bodyMedium)
                    items.forEach { line ->
                        Row(Modifier.padding(top = Gap.Tight)) {
                            Text("•  ", color = c.muted, style = MaterialTheme.typography.bodySmall)
                            Text(line, color = c.muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

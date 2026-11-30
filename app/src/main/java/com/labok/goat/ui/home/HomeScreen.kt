package com.labok.goat.ui.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.produceState
import com.labok.goat.ui.tweaks.CoverDpiCard
import com.labok.goat.data.display.CoverScreen
import com.labok.goat.ui.liquid.LiquidMotion
import com.labok.goat.ui.liquid.SmoothShape
import com.labok.goat.feature.statusbar.StatusBarHideCard
import com.labok.goat.AppBuild
import android.Manifest
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.labok.goat.R
import com.labok.goat.background.ExternalChangeNotifier
import com.labok.goat.data.lab.LabUnlock
import com.labok.goat.domain.ScreenPolicy
import com.labok.goat.ui.about.AboutSheet
import com.labok.goat.ui.about.ChangelogSheet
import com.labok.goat.ui.about.PermissionsSheet
import com.labok.goat.ui.about.ReportMail
import com.labok.goat.ui.about.SettingsScreen
import com.labok.goat.ui.advanced.AdvancedSheet
import com.labok.goat.ui.appsize.AppSizeGuideSheet
import com.labok.goat.ui.appsize.AppSizeHelpSheet
import com.labok.goat.ui.appsize.AppSizeResetSheet
import com.labok.goat.ui.appsize.AppSizeScreen
import com.labok.goat.ui.art.DeviceShape
import com.labok.goat.ui.art.FoldGeometry
import com.labok.goat.ui.art.LocalDeviceShape
import com.labok.goat.ui.art.ReportFlightArt
import com.labok.goat.ui.camera.CameraMuteHelpSheet
import com.labok.goat.ui.camera.CameraMuteScreen
import com.labok.goat.ui.components.ContentMaxWidth
import com.labok.goat.ui.components.Gap
import com.labok.goat.ui.components.Space
import com.labok.goat.ui.components.Tile
import com.labok.goat.ui.components.copyText
import com.labok.goat.ui.components.featurePadding
import com.labok.goat.ui.help.GrantGuideSheet
import com.labok.goat.ui.help.HelpSheet
import com.labok.goat.ui.lab.AirplaneHelpSheet
import com.labok.goat.ui.lab.AmbientScreen
import com.labok.goat.ui.lab.ClipShareHelpSheet
import com.labok.goat.ui.lab.FlexHelpSheet
import com.labok.goat.ui.lab.LabAirplaneScreen
import com.labok.goat.ui.lab.LabFlexScreen
import com.labok.goat.ui.lab.LabIconsScreen
import com.labok.goat.ui.lab.LabNoteScreen
import com.labok.goat.ui.lab.LabScreen
import com.labok.goat.ui.lab.StatusIconsHelpSheet
import com.labok.goat.ui.lab.UsageStatsHelpSheet
import com.labok.goat.ui.lab.UsageStatsScreen
import com.labok.goat.ui.lab.VoiceScreen
import com.labok.goat.ui.liquid.LiquidMenu
import com.labok.goat.ui.liquid.LiquidToast
import com.labok.goat.ui.liquid.LocalLiquid
import com.labok.goat.ui.liquid.LocalReduceMotion
import com.labok.goat.ui.liquid.Text
import com.labok.goat.ui.liquid.liquidReveal
import com.labok.goat.ui.liquid.rememberLiquidHaptics
import com.labok.goat.ui.nav.FeatureSupport
import com.labok.goat.ui.nav.GLASS_ALPHA
import com.labok.goat.ui.nav.NavGlyph
import com.labok.goat.ui.nav.NavItem
import com.labok.goat.ui.nav.NavSection
import com.labok.goat.ui.nav.NEW_BADGE_NAV
import com.labok.goat.ui.nav.NewBadge
import com.labok.goat.ui.nav.SideDrawerContent
import com.labok.goat.ui.rotate.ShakeCalibrationSheet
import com.labok.goat.ui.rotate.ShakeRotateHelpSheet
import com.labok.goat.ui.rotate.PowerRotateScreen
import com.labok.goat.ui.rotate.PowerRotateHelpSheet
import com.labok.goat.ui.rotate.ShakeRotateScreen
import com.labok.goat.ui.rotate.VolumeRotateHelpSheet
import com.labok.goat.ui.rotate.VolumeRotateScreen
import com.labok.goat.ui.sizetest.RowCountOverlay
import com.labok.goat.ui.sizetest.SizeTestSheet
import com.labok.goat.ui.text.Copy
import com.labok.goat.ui.tweaks.AnimationHelpSheet
import com.labok.goat.ui.tweaks.AnimationScreen
import com.labok.goat.ui.tweaks.BloatHelpSheet
import com.labok.goat.ui.tweaks.BloatScreen
import com.labok.goat.ui.tweaks.DarkHelpSheet
import com.labok.goat.ui.tweaks.DarkScreen
import com.labok.goat.ui.tweaks.DozeHelpSheet
import com.labok.goat.ui.tweaks.DozeScreen
import com.labok.goat.ui.tweaks.GosHelpSheet
import com.labok.goat.ui.tweaks.GosScreen
import com.labok.goat.ui.tweaks.RefreshHelpSheet
import com.labok.goat.ui.tweaks.RefreshScreen
import com.labok.goat.ui.tweaks.ResolutionHelpSheet
import com.labok.goat.ui.tweaks.ResolutionScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 이 너비(dp) 이상이면 사이드바를 늘 펼쳐 둔다(폴드 내부 화면·태블릿). */
private const val WIDE_DP = 600

/** 하단 시트 종류. 한 번에 하나만 연다. */
private enum class Sheet { HELP, GUIDE, TEST, ADVANCED, RESET, ABOUT, APP_HELP, APP_GUIDE, APP_RESET, POWER_HELP, SHAKE_HELP, SHAKE_CALIBRATE, CAMERA_HELP, ANIM_HELP, BLOAT_HELP, REFRESH_HELP, GOS_HELP, DARK_HELP, RES_HELP, DOZE_HELP, CHANGELOG, PERMISSIONS, FLEX_HELP, GOAT_PANEL, ICONS_HELP, AIRPLANE_HELP, VOLUME_HELP, CLIP_HELP, STATS_HELP }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(
    vm: HomeViewModel = viewModel(),
    /** 처음 보여 줄 기능 화면(NavItem 이름). 화면 점검 도구(tools/ui-sweep.sh)가 각 화면을 바로 열 때 쓴다. */
    openScreen: String? = null,
    /** 처음 띄울 시트(Sheet 이름). 보여 주기만 하고 아무것도 실행하지 않는다. */
    openSheet: String? = null
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val message by vm.messages.collectAsStateWithLifecycle()
    val toast = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val c = LocalLiquid.current
    var sheet by remember { mutableStateOf<Sheet?>(null) }
    // 줄 세기 화면(크기 테스트에서 연다). 닫으면 크기 테스트로 돌아간다.
    var counting by remember { mutableStateOf(false) }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    var menu by remember { mutableStateOf(false) }
    // 사이드바에서 고른 기능(화면). 기능 안의 세부 설정은 점 세 개 메뉴에 있다.
    var feature by rememberSaveable { mutableStateOf(NavItem.HOME) }
    // 새 기능 점: 화면을 보고 나가면 그 화면의 새 기능을 본 것으로 둔다(보는 동안은 카드에 '새 기능'이 보인다)
    val badgeContext = LocalContext.current
    DisposableEffect(feature) {
        val shown = feature
        onDispose { NewBadge.markSeen(badgeContext, NEW_BADGE_NAV[shown]) }
    }
    // 화면에 보이는 기능. 사이드바에서 고르면 방울 이동을 보여 준 뒤 사이드바가 닫히면서 바뀐다(물방울 번짐 전환).
    var shown by rememberSaveable { mutableStateOf(NavItem.HOME) }
    // 점검 도구용 진입: 이름이 맞을 때만 그 화면·시트를 연다(실험실 항목은 열린 경우에만)
    LaunchedEffect(openScreen, openSheet) {
        val item = openScreen?.let { n -> runCatching { NavItem.valueOf(n) }.getOrNull() }
        if (item != null && (item !in NavItem.LAB_ITEMS || LabUnlock.unlocked)) {
            feature = item
            shown = item
        }
        openSheet?.let { n -> runCatching { Sheet.valueOf(n) }.getOrNull() }?.let { sheet = it }
    }
    var flying by remember { mutableStateOf<(() -> Unit)?>(null) }
    // 다음 화면이 번지기 시작할 자리(홈 카드를 누른 곳, 화면 기준). 사이드바에서 고르면 null.
    var revealFrom by remember { mutableStateOf<Offset?>(null) }
    // 기능 화면 영역의 화면 위치(넓은 화면에서는 사이드바만큼 오른쪽). 번짐 시작점을 이 영역 기준으로 바꾼다.
    var contentOrigin by remember { mutableStateOf(Offset.Zero) }

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    // 문의·문제 신고 공통: 진단 파일을 저장하고, 방울이 날아가는 장면 뒤 개발자에게 보내는 메일을 연다(로그 첨부).
    val mail: (ReportMail.Kind, Boolean) -> Unit = { kind, share ->
        scope.launch {
            val uris = vm.exportDiagnostics()
            if (uris.isEmpty()) vm.say(Copy.TOAST_REPORT_FAILED)
            flying = {
                flying = null
                if (uris.isNotEmpty()) vm.say(Copy.TOAST_REPORT_SAVED)
                ReportMail.send(context, kind, uris, share)
            }
        }
    }
    // 문제 신고는 보낼 방법을 먼저 고른다: 점 세 개 메뉴가 닫힌 뒤 같은 자리에서 물방울 메뉴가 다시 부풀어 오른다
    var reportMenu by remember { mutableStateOf(false) }
    val report: () -> Unit = { reportMenu = true }

    LifecycleResumeEffect(Unit) {
        vm.refresh()
        onPauseOrDispose { }
    }
    // 앱을 연 채로 접거나 펴면 바로 반영한다.
    val configuration = LocalConfiguration.current
    LaunchedEffect(configuration.screenWidthDp, configuration.screenHeightDp, configuration.densityDpi) { vm.refresh() }
    DisposableEffect(Unit) {
        val dm = context.getSystemService(DisplayManager::class.java)
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) = vm.onDisplayChanged()
            override fun onDisplayRemoved(displayId: Int) = vm.onDisplayChanged()
            override fun onDisplayChanged(displayId: Int) = vm.onDisplayChanged()
        }
        dm.registerDisplayListener(listener, null)
        onDispose { dm.unregisterDisplayListener(listener) }
    }
    // 준비(권한) 전에는 PC에서 명령을 실행하는 즉시 알아차리도록 화면이 보이는 동안 확인한다.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(state.hasPermission, state.loading) {
        if (!state.loading && !state.hasPermission) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(2_500)
                    vm.refresh()
                }
            }
        }
    }
    // 처음 열었는데 권한이 없으면 시작하기(권한 설정) 안내를 한 번 바로 연다. 닫으면 다시 자동으로 열지 않는다
    // (홈 맨 위 '준비하기' 카드로 언제든 다시 열 수 있다).
    val firstRunPrefs = remember { context.getSharedPreferences("first_run", Context.MODE_PRIVATE) }
    LaunchedEffect(state.hasPermission, state.loading) {
        if (state.loading || state.hasPermission || firstRunPrefs.getBoolean("setup_shown", false)) return@LaunchedEffect
        firstRunPrefs.edit().putBoolean("setup_shown", true).apply()
        sheet = Sheet.GUIDE
    }
    // 권한 초기화 뒤 PC에서 회수되면 시트를 닫고 알린다(이후 권한 설정 안내가 맨 위에 뜬다).
    var hadPermission by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(state.hasPermission, state.loading) {
        if (state.loading) return@LaunchedEffect
        if (hadPermission == true && !state.hasPermission) {
            if (sheet == Sheet.RESET) sheet = null
            vm.say(Copy.TOAST_PERMISSION_REMOVED)
        }
        hadPermission = state.hasPermission
    }
    LaunchedEffect(message) {
        message?.let {
            toast.showSnackbar(it)
            vm.messageShown()
        }
    }

    // 그림이 이 기기의 실제 화면비를 따르도록, 학습한 두 화면 비율을 모든 그림(시트 포함)에 내려 준다.
    val screenAspect = LocalConfiguration.current.let { cfg -> minOf(cfg.screenWidthDp, cfg.screenHeightDp).toFloat() / maxOf(cfg.screenWidthDp, cfg.screenHeightDp).coerceAtLeast(1) }
    val deviceShape = DeviceShape(
        cover = state.aspectOf(ScreenPolicy.Role.OUTER) ?: if (state.foldable) FoldGeometry.COVER_ASPECT else screenAspect,
        inner = state.aspectOf(ScreenPolicy.Role.INNER) ?: FoldGeometry.INNER_ASPECT
    )
    CompositionLocalProvider(LocalDeviceShape provides deviceShape) {
        // 사이드바는 기능 단위. DPI를 다루는 두 기능은 '화면 배율'로, 그 밖의 유틸은 '편의 기능'으로 묶는다. 조사 도구는 lab 빌드에서만.
        // 이 기기에서 쓸 수 없는 기능은 숨긴다(실험실을 열면 모두 보인다, [FeatureSupport])
        FeatureSupport.version
        // 11-03 소장님 "카테고리화로 접근성 높이고 직관적으로": 사용자가 하고 싶은 일로 묶는다.
        // 실험실 기능(염소 열 번)은 목적별 칸에 섞지 않고 맨 아래 '실험실' 칸에 모은다(11-29 소장님 「실험실 기능은 메뉴에서 실험실로 몰아줘」).
        // 이 기기에서 쓸 수 없는 기능은 숨기고(실험실을 열면 모두 보인다), 비는 칸은 칸째 숨긴다(폴드가 아니면 '폴더블' 칸이 없다)
        val lab = LabUnlock.unlocked
        fun labOf(item: NavItem) = item.takeIf { lab }
        val sections = buildList {
            add(NavSection("", listOf(NavItem.HOME)))
            fun section(title: String, vararg items: NavItem?) {
                val shown = items.filterNotNull().filter { FeatureSupport.visible(context, it) }
                if (shown.isNotEmpty()) add(NavSection(title, shown))
            }
            // 화면 크기: 글자·화면이 크다/작다
            section(Copy.MENU_SECTION_SCREEN, NavItem.DPI_MATCH, NavItem.APP_SIZE, NavItem.RESOLUTION)
            // 화면 표시: 부드러움(주사율·애니메이션)과 색(다크)
            section(Copy.MENU_SECTION_DISPLAY, NavItem.REFRESH, NavItem.ANIMATION, NavItem.DARK)
            // 상단바·조작: 손으로 다루는 것(상단바·회전·버튼)
            section(Copy.MENU_SECTION_TOOLS, NavItem.STATUS_ICONS, NavItem.SHAKE_ROTATE, NavItem.POWER_ROTATE, NavItem.VOLUME_ROTATE)
            // 폴더블: 접는 폰에서만
            section(Copy.MENU_SECTION_FOLD, NavItem.AUTO_FLEX)
            section(Copy.MENU_SECTION_SYSTEM, NavItem.GOS, NavItem.DOZE)
            section(Copy.MENU_SECTION_SOUND, NavItem.CAMERA_MUTE, NavItem.AIRPLANE)
            section(Copy.MENU_SECTION_CLEAN, NavItem.APP_CLEANUP)
            section(Copy.MENU_SECTION_SHARE, NavItem.LAB_NOTE)
            section(Copy.text(R.string.menu_section_stats), NavItem.LAB_STATS)
            // 실험실: 실험실 기능 전부(앰비언트·음성 입력·조사 도구). 조사 도구는 lab 빌드면 잠금과 상관없이 보인다
            section(Copy.MENU_SECTION_LAB, labOf(NavItem.LAB_AMBIENT), labOf(NavItem.LAB_VOICE), NavItem.LAB_TOOLS.takeIf { AppBuild.lab || lab })
        }
        // 점 세 개 메뉴: 지금 기능만의 도구를 먼저, 공통 항목(사용 방법·권한 설정·문제 신고·초기화)은 같은 순서로 뒤에 둔다.
        val common = { help: Sheet, guide: Sheet, reset: Sheet ->
            listOf(
                Copy.MENU_HELP to { sheet = help },
                Copy.MENU_GUIDE to { sheet = guide },
                Copy.MENU_REPORT to report,
                Copy.MENU_RESET to { sheet = reset }
            )
        }
        val menuItems = when (shown) {
            NavItem.DPI_MATCH -> listOfNotNull(
                // 크기 테스트는 두 화면을 비교하는 도구라 폴드에서만
                (Copy.SIZE_TEST to { sheet = Sheet.TEST }).takeIf { state.foldable },
                Copy.MENU_ADVANCED to { sheet = Sheet.ADVANCED }
            ) + common(Sheet.HELP, Sheet.GUIDE, Sheet.RESET)
            NavItem.APP_SIZE -> common(Sheet.APP_HELP, Sheet.APP_GUIDE, Sheet.APP_RESET)
            // 권한은 고급 화면 배율 설정과 같은 시스템 설정 권한이라 같은 권한 설정 안내를 연다. 초기화할 것은 없다.
            NavItem.POWER_ROTATE -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.POWER_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.APP_GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.SHAKE_ROTATE -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.SHAKE_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.GUIDE },
                Copy.MENU_REPORT to report
            )
            // Shizuku 연결 안내는 앱별 화면 배율 설정과 같은 시트를 쓴다
            NavItem.CAMERA_MUTE -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.CAMERA_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.APP_GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.VOLUME_ROTATE -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.VOLUME_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.ANIMATION -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.ANIM_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.APP_CLEANUP -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.BLOAT_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.APP_GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.REFRESH -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.REFRESH_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.APP_GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.GOS -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.GOS_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.APP_GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.DOZE -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.DOZE_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.APP_GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.RESOLUTION -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.RES_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.DARK -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.DARK_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.APP_GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.HOME -> listOf(Copy.MENU_REPORT to report)
            // 자동 플렉스는 Shizuku가 필요해 Shizuku 연결 안내(앱별 화면 배율 설정과 같은 시트)를 연다
            NavItem.AUTO_FLEX -> listOf(
                Copy.MENU_GOAT_PANEL to { sheet = Sheet.GOAT_PANEL },
                Copy.MENU_HELP to { sheet = Sheet.FLEX_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.APP_GUIDE },
                Copy.MENU_REPORT to report
            )
            // 상태 표시줄 아이콘·비행기 모드 무선은 시스템 설정 권한(보안 설정 쓰기)으로 바꿔 같은 권한 설정 안내를 연다
            NavItem.STATUS_ICONS -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.ICONS_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.AIRPLANE -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.AIRPLANE_HELP },
                Copy.MENU_GUIDE to { sheet = Sheet.GUIDE },
                Copy.MENU_REPORT to report
            )
            NavItem.LAB_NOTE -> listOf(
                Copy.MENU_HELP to { sheet = Sheet.CLIP_HELP },
                Copy.MENU_REPORT to report
            )
            NavItem.LAB_STATS -> listOf(Copy.MENU_HELP to { sheet = Sheet.STATS_HELP }, Copy.MENU_REPORT to report)
            NavItem.LAB_TOOLS, NavItem.LAB_AMBIENT, NavItem.LAB_VOICE -> listOf(Copy.MENU_REPORT to report)
            NavItem.SETTINGS -> listOf(Copy.MENU_REPORT to report)
        }
        // 기본 기능(화면 크기 맞추기) 화면. 기능 전환 애니메이션 안에서 그린다.
        val dpiMatchList: @Composable (PaddingValues) -> Unit = { inner ->
            val cover by produceState<com.labok.goat.data.display.DisplayDensity?>(null) { value = withContext(Dispatchers.IO) { CoverScreen.find(context) } }
            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = featurePadding(inner),
                verticalArrangement = Arrangement.spacedBy(Gap.Card),
                modifier = Modifier.fillMaxWidth()
            ) {
                // 고정 카드에도 키를 둬, 위에 할 일 카드가 생기거나 없어져도 카드 상태(스위치·슬라이더 방울)가 유지되게 한다.
                // 할 일 카드가 끼어들거나 빠질 때 아래 카드가 한 번에 튀지 않고 미끄러지게 animateItem을 둔다.
                item(key = "card:status") {
                    Box(Modifier.animateItem().widthIn(max = ContentMaxWidth)) {
                        StatusCard(state) { on ->
                            if (on && !ExternalChangeNotifier.canNotify(context)) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            vm.setAuto(on)
                        }
                    }
                }
                items(todosOf(state), key = { it.key }) { todo ->
                    Box(Modifier.animateItem().widthIn(max = ContentMaxWidth)) {
                        TodoCard(todo) { action ->
                            when (action) {
                                TodoAction.SETUP -> sheet = Sheet.GUIDE
                                TodoAction.RELEARN -> vm.resetLearned()
                                TodoAction.APPLY -> vm.applyNow()
                                TodoAction.AUTO -> vm.setAuto(true)
                                TodoAction.REPORT -> report()
                                TodoAction.ADOPT -> vm.resolveExternal(adopt = true)
                                TodoAction.RESTORE -> vm.resolveExternal(adopt = false)
                            }
                        }
                    }
                }
                item(key = "card:size") { Box(Modifier.animateItem().widthIn(max = ContentMaxWidth)) { SizeCard(state, vm, onTest = { sheet = Sheet.TEST }) } }
                // 플립 커버 화면 DPI(이슈 #1): 플립에서 두 번째 디스플레이가 보일 때만
                cover?.let { cd -> item(key = "card:cover") { Box(Modifier.animateItem().widthIn(max = ContentMaxWidth)) { CoverDpiCard(cd) } } }
            }
        }

        // 위쪽 제목 줄: 아래 내용이 비치는 반투명 블러(내용은 haze 원본, 제목 줄은 haze 자식)
        val haze = remember { HazeState() }
        // 넓은 화면(폴드 내부 화면·태블릿)에서는 사이드바를 왼쪽에 늘 펼쳐 두고, 좁은 화면에서는 ☰로 여닫는다.
        val wide = LocalConfiguration.current.screenWidthDp >= WIDE_DP
        val haptics = rememberLiquidHaptics()
        // 사이드바가 열리고 닫힐 때(넓은 화면은 늘 펼쳐 있어 울리지 않는다)
        var drawerWasOpen by remember { mutableStateOf(false) }
        LaunchedEffect(drawer.targetValue) {
            val open = drawer.targetValue == DrawerValue.Open
            if (!wide && open != drawerWasOpen) {
                if (open) haptics.open() else haptics.close()
            }
            drawerWasOpen = open
        }
        // 뒤로 가기: 열린 사이드바를 먼저 닫고, 다른 기능 화면이면 홈으로 돌아간다. 홈에서만 앱을 닫는다.
        BackHandler(enabled = drawer.isOpen || shown != NavItem.HOME) {
            if (drawer.isOpen) {
                scope.launch { drawer.close() }
            } else {
                revealFrom = null
                feature = NavItem.HOME
                shown = NavItem.HOME
            }
        }
        val drawerItems: @Composable () -> Unit = {
            SideDrawerContent(sections, current = feature, visible = wide || drawer.targetValue == DrawerValue.Open, glass = !wide, animateSelection = wide, onAbout = {
                // 사이드바 맨 아래 '앱 설정': 앱 정보·업데이트·기록 파일·UI 탄성을 모은 화면으로 간다
                revealFrom = null
                feature = NavItem.SETTINGS
                shown = NavItem.SETTINGS
                scope.launch { drawer.close() }
            }, onSelect = { item, at ->
                // 방울이 고른 항목으로 옮겨 가는 동안, 새 화면이 누른 줄에서 번져 나오고 사이드바도 함께 닫힌다(한 동작으로 이어지게).
                val moved = item != feature
                if (moved) haptics.segment()
                revealFrom = at
                feature = item
                shown = item
                scope.launch { drawer.close() }
            })
        }
        val main: @Composable () -> Unit = {
            Scaffold(
                containerColor = c.bg,
                topBar = {
                    // 11-04 소장님 "상단 노티바(상태 표시줄)를 투명하게"(설정 앱처럼) + "여기까진 블러 먹여줘야지": 상태 표시줄 칸과 제목 줄을
                    // 한 장의 블러로 덮되(그라데이션 없음) 덮는 색을 옅게 해 아래 내용이 흐리게 비친다. 블러 판은 자리를 차지하지 않는다(높이 0으로 배치).
                    Box {
                        val status = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                        val bar = status + TOP_BAR_HEIGHT
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .layout { m, cons ->
                                    val p = m.measure(cons.copy(minHeight = 0, maxHeight = Constraints.Infinity))
                                    layout(p.width, 0) { p.place(0, 0) }
                                }
                                .height(bar)
                                .hazeChild(haze, HazeStyle(backgroundColor = c.bg, tint = HazeTint(c.bg.copy(alpha = TOP_TINT)), blurRadius = 24.dp, noiseFactor = 0f))
                        )
                        TopAppBar(
                            title = {
                                AnimatedContent(
                                    targetState = shown,
                                    transitionSpec = {
                                        (fadeIn(tween(LiquidMotion.FADE_IN_MS, delayMillis = 120, easing = LiquidMotion.Ease)) + slideInVertically(tween(LiquidMotion.APPEAR_MS, delayMillis = 120, easing = LiquidMotion.Appear)) { it / 2 }) togetherWith
                                            (fadeOut(tween(LiquidMotion.FADE_OUT_MS, easing = LiquidMotion.Ease)) + slideOutVertically(tween(LiquidMotion.FADE_OUT_MS, easing = LiquidMotion.Ease)) { -it / 2 })
                                    },
                                    label = "title"
                                ) { f ->
                                    // 메뉴 아이콘(사이드바·홈 타일과 같은 그림)과 제목
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(Tile.Icon).clip(SmoothShape(Tile.IconRadius)).background(c.ink), contentAlignment = Alignment.Center) {
                                            NavGlyph(f.icon, c.onInk, Modifier.size(Tile.IconGlyph))
                                        }
                                        Spacer(Modifier.width(Space.IconText))
                                        Text(
                                            f.label,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = (-0.3).sp
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent, scrolledContainerColor = Color.Transparent),
                            navigationIcon = {
                                if (!wide) IconButton(onClick = { scope.launch { drawer.open() } }) { Icon(Icons.Outlined.Menu, stringResource(R.string.home_open_feature_menu)) }
                            },
                            actions = {
                                Box {
                                    IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, stringResource(R.string.home_settings_menu)) }
                                    LiquidMenu(expanded = menu, onDismiss = { menu = false }, items = menuItems)
                                    LiquidMenu(
                                        expanded = reportMenu,
                                        onDismiss = { reportMenu = false },
                                        items = listOf(
                                            Copy.REPORT_VIA_MAIL to { mail(ReportMail.Kind.REPORT, false) },
                                            Copy.REPORT_VIA_SHARE to { mail(ReportMail.Kind.REPORT, true) }
                                        )
                                    )
                                }
                            }
                        )
                    }
                },
                snackbarHost = { SnackbarHost(toast) { LiquidToast(it.visuals.message) } }
            ) { inner ->
                // 기능을 바꾸면 새 화면이 왼쪽(사이드바 쪽)에서 물방울처럼 번지며 덮는다. 이전 화면은 다 덮인 뒤 사라진다.
                AnimatedContent(
                    targetState = shown,
                    modifier = Modifier.haze(haze).onGloballyPositioned { contentOrigin = it.positionInRoot() },
                    transitionSpec = {
                        (EnterTransition.None togetherWith fadeOut(tween(1, delayMillis = 600))).apply { targetContentZIndex = 1f }
                    },
                    label = "feature"
                ) { f ->
                    // 처음 그릴 때가 들어오는 중(PreEnter)이면 번짐 전환, 앱을 처음 열 때(Visible)는 그대로 그린다
                    val entering = remember { transition.currentState == EnterExitState.PreEnter }
                    Box(
                        Modifier
                            .fillMaxSize()
                            // 홈 카드를 눌러 왔으면 누른 자리에서, 사이드바에서 왔으면 왼쪽(사이드바 쪽)에서 번진다
                            .liquidReveal(entering) { size -> revealFrom?.minus(contentOrigin) ?: Offset(0f, size.height * 0.3f) }
                            .background(c.bg)
                    ) {
                        when (f) {
                            NavItem.DPI_MATCH -> dpiMatchList(inner)
                            NavItem.APP_SIZE -> AppSizeScreen(inner, onGuide = { sheet = Sheet.APP_GUIDE }, onReset = { sheet = Sheet.APP_RESET })
                            NavItem.POWER_ROTATE -> PowerRotateScreen(inner, onGuide = { sheet = Sheet.GUIDE })
                            NavItem.SHAKE_ROTATE -> ShakeRotateScreen(inner, onGuide = { sheet = Sheet.GUIDE }, onCalibrate = { sheet = Sheet.SHAKE_CALIBRATE })
                            NavItem.CAMERA_MUTE -> CameraMuteScreen(inner, onConnect = { sheet = Sheet.APP_GUIDE })
                            NavItem.HOME -> Dashboard(inner, state, sections, onOpen = { item, at ->
                                revealFrom = at
                                feature = item
                                shown = item
                            }, onSetup = { sheet = Sheet.GUIDE }, onConnect = { sheet = Sheet.APP_GUIDE })
                            NavItem.ANIMATION -> AnimationScreen(inner, permitted = state.hasPermission, onGuide = { sheet = Sheet.GUIDE })
                            NavItem.APP_CLEANUP -> BloatScreen(inner, onConnect = { sheet = Sheet.APP_GUIDE })
                            NavItem.REFRESH -> RefreshScreen(inner, onConnect = { sheet = Sheet.APP_GUIDE })
                            NavItem.GOS -> GosScreen(inner, onConnect = { sheet = Sheet.APP_GUIDE })
                            NavItem.DOZE -> DozeScreen(inner, onConnect = { sheet = Sheet.APP_GUIDE })
                            NavItem.RESOLUTION -> ResolutionScreen(inner, permitted = state.hasPermission, onGuide = { sheet = Sheet.GUIDE })
                            NavItem.DARK -> DarkScreen(inner, onConnect = { sheet = Sheet.APP_GUIDE })
                            NavItem.AIRPLANE -> LabAirplaneScreen(inner, permitted = state.hasPermission, onGuide = { sheet = Sheet.GUIDE })
                            NavItem.STATUS_ICONS -> LabIconsScreen(inner, permitted = state.hasPermission, onGuide = { sheet = Sheet.GUIDE }, hideCard = { StatusBarHideCard() })
                            NavItem.AUTO_FLEX -> LabFlexScreen(inner)
                            NavItem.LAB_TOOLS -> LabScreen(inner)
                            NavItem.LAB_STATS -> UsageStatsScreen(inner)
                            NavItem.LAB_AMBIENT -> AmbientScreen(inner)
                            NavItem.LAB_VOICE -> VoiceScreen(inner)
                            NavItem.LAB_NOTE -> LabNoteScreen(inner)
                            NavItem.VOLUME_ROTATE -> VolumeRotateScreen(inner, permitted = state.hasPermission, onGuide = { sheet = Sheet.GUIDE })
                            NavItem.SETTINGS -> SettingsScreen(inner, onAbout = { sheet = Sheet.ABOUT }, onChangelog = { sheet = Sheet.CHANGELOG }, onPermissions = { sheet = Sheet.PERMISSIONS })
                        }
                    }
                }
            }
        }
        // 서랍·시트가 덮으면 뒤 화면을 흐린다(덮개는 반투명이라 흐려진 화면이 살짝 비친다). 동작 줄이기면 바로 바꾼다.
        val reduce = LocalReduceMotion.current
        val covered = sheet != null || (!wide && drawer.targetValue == DrawerValue.Open)
        val behind by animateDpAsState(if (covered) BEHIND_BLUR else 0.dp, if (reduce) snap() else tween(LiquidMotion.EXPAND_MS, easing = LiquidMotion.Soft), label = "behindBlur")
        // 줄 세기 화면이 덮는 동안 가려진 홈 카드가 화면 읽기 초점에 잡히지 않게 한다(QA 1차)
        val hideBehind = if (counting) Modifier.clearAndSetSemantics { } else Modifier
        if (wide) {
            Row(Modifier.fillMaxSize().background(c.bg).blur(behind).then(hideBehind)) {
                drawerItems()
                Box(Modifier.weight(1f)) { main() }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawer,
                scrimColor = c.ink.copy(alpha = 0.16f),
                drawerContent = drawerItems
            ) { Box(Modifier.blur(behind).then(hideBehind)) { main() } }
        }

        if (counting) {
            RowCountOverlay(onClose = {
                // 시트(별도 창)를 먼저 다시 띄워 줄 화면 위로 올라오게 하고, 다 올라온 뒤 줄 화면을 거둔다.
                // 순서를 바꾸면 그사이 홈 화면이 몇 프레임 비쳐 깜빡여 보인다
                sheet = Sheet.TEST
                scope.launch {
                    delay(450)
                    counting = false
                }
            })
        }

        flying?.let { done ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { ReportFlightArt(onDone = done) }
        }

        sheet?.let { current ->
            ModalBottomSheet(
                onDismissRequest = { sheet = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                // 기본 손잡이는 화면 읽기에서 이름 없는 요소로 잡혀, 모양은 그대로 두고 우리말 이름만 붙인다(닫기·펼치기 동작은 시트가 붙인다)
                dragHandle = { Box(Modifier.clearAndSetSemantics { contentDescription = Copy.SHEET_HANDLE }) { BottomSheetDefaults.DragHandle() } },
                containerColor = c.bg.copy(alpha = GLASS_ALPHA),
                scrimColor = c.ink.copy(alpha = 0.16f)
            ) {
                when (current) {
                    Sheet.HELP -> HelpSheet(state, onOpenGuide = { sheet = Sheet.GUIDE })
                    Sheet.GUIDE -> GrantGuideSheet(state.hasPermission, onCopied = { vm.say(Copy.TOAST_COPIED) })
                    Sheet.TEST -> SizeTestSheet(state, onCount = {
                        sheet = null
                        counting = true
                    }, onCalibrate = vm::setRulerPpi)
                    Sheet.ADVANCED -> AdvancedSheet(state, onClearLogs = {
                        vm.clearDiagnostics()
                        // 앱 안 알림(스낵바)은 시트 창 아래에 깔려 보이지 않으므로 시스템 토스트로 알린다
                        Toast.makeText(context, Copy.TOAST_LOGS_CLEARED, Toast.LENGTH_SHORT).show()
                    })
                    Sheet.RESET -> ResetSheet(
                        canReset = state.hasPermission,
                        foldable = state.foldable,
                        onRelearn = {
                            sheet = null
                            vm.resetLearned()
                        },
                        onDefault = {
                            sheet = null
                            vm.resetToDefault()
                        },
                        onResetPermission = vm::resetPermissionState,
                        onPoll = { vm.refresh() },
                        onCopy = { text -> if (copyText(context, text, "adb")) vm.say(Copy.TOAST_COPIED) }
                    )
                    Sheet.ABOUT -> AboutSheet(onMail = { ReportMail.inquiry(context) })
                    Sheet.APP_HELP -> AppSizeHelpSheet(foldable = state.foldable, onConnect = { sheet = Sheet.APP_GUIDE })
                    Sheet.APP_GUIDE -> AppSizeGuideSheet()
                    Sheet.APP_RESET -> AppSizeResetSheet(onDone = { msg ->
                        sheet = null
                        vm.say(msg)
                    })
                    Sheet.POWER_HELP -> PowerRotateHelpSheet()
                    Sheet.SHAKE_HELP -> ShakeRotateHelpSheet()
                    Sheet.SHAKE_CALIBRATE -> ShakeCalibrationSheet(onClose = { sheet = null })
                    Sheet.CAMERA_HELP -> CameraMuteHelpSheet()
                    Sheet.FLEX_HELP -> FlexHelpSheet()
                    Sheet.GOAT_PANEL -> com.labok.goat.ui.lab.GoatPanelSheet()
                    Sheet.ANIM_HELP -> AnimationHelpSheet()
                    Sheet.BLOAT_HELP -> BloatHelpSheet()
                    Sheet.REFRESH_HELP -> RefreshHelpSheet()
                    Sheet.GOS_HELP -> GosHelpSheet()
                    Sheet.DOZE_HELP -> DozeHelpSheet()
                    Sheet.ICONS_HELP -> StatusIconsHelpSheet()
                    Sheet.AIRPLANE_HELP -> AirplaneHelpSheet()
                    Sheet.VOLUME_HELP -> VolumeRotateHelpSheet()
                    Sheet.CLIP_HELP -> ClipShareHelpSheet()
                    Sheet.STATS_HELP -> UsageStatsHelpSheet()
                    Sheet.CHANGELOG -> ChangelogSheet()
                    Sheet.PERMISSIONS -> PermissionsSheet()
                    Sheet.DARK_HELP -> DarkHelpSheet()
                    Sheet.RES_HELP -> ResolutionHelpSheet()
                }
            }
        }
    }
}

/** 서랍·시트가 덮었을 때 뒤 화면 흐림 반지름. */
private val BEHIND_BLUR = 14.dp

/** 상태 표시줄·제목 줄을 덮는 색의 진하기. 예전 0.7은 거의 막힌 띠라, 아래 내용이 흐리게 비치도록 낮췄다. */
private const val TOP_TINT = 0.45f

/** Material 제목 줄 높이(상태 표시줄 아래). */
private val TOP_BAR_HEIGHT = 64.dp

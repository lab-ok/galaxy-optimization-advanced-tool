package com.labok.goat.ui.nav

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import com.labok.goat.R
import com.labok.goat.data.lab.LabUnlock
import com.labok.goat.ui.liquid.LocalReduceMotion
import com.labok.goat.ui.liquid.UiGoat
import com.labok.goat.ui.text.Copy
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** 염소 표정. */
enum class Mood { CALM, SQUINT, CRY, ANGRY }

/**
 * 염소 아이콘의 표정(사이드바 머리·앱 정보·홈 머리). 화면을 열면 편한 표정 가운데 하나로 시작하고, 누를 때마다 당황·울음·화남
 * 그림 가운데 지금과 다른 하나로 한 번 바뀐 뒤 그대로 둔다(저절로 돌아오거나 단계별로 바뀌지 않는다).
 */
class GoatMoodState {
    var mood by mutableStateOf(Mood.CALM)
        private set

    /** 지금 표정 묶음 안에서 고른 그림 번호(묶음 크기로 나눈 나머지를 쓴다). */
    var variant by mutableIntStateOf(Random.nextInt(1000))
        private set
    internal var presses by mutableIntStateOf(0)
        private set
    private val taps = ArrayDeque<Long>()

    /** 쉬지 않고 이어서 누른 횟수. */
    private var streak = 0

    /** 지금까지 쉬지 않고 이어서 누른 횟수(실험실 열기용). */
    val streakNow get() = streak

    /** 눌렀다. 반응 그림을 지금과 다른 한 장으로 바꾸고 true를 돌려준다. */
    fun press(now: Long = System.currentTimeMillis()): Boolean {
        streak = if (taps.isNotEmpty() && now - taps.last() <= STREAK_GAP_MS) streak + 1 else 1
        taps.addLast(now)
        while (taps.isNotEmpty() && now - taps.first() > WINDOW_MS) taps.removeFirst()
        presses++
        // 반응 그림 8장 가운데 지금과 다른 한 장
        val current = REACTIONS.indexOfFirst { it.first == mood && it.second == variant % faceCount(mood) }
        var pick = Random.nextInt(REACTIONS.size)
        if (pick == current) pick = (pick + 1 + Random.nextInt(REACTIONS.size - 1)) % REACTIONS.size
        mood = REACTIONS[pick].first
        variant = REACTIONS[pick].second
        return true
    }

    /**
     * 누르는 힘 배수: 연달아 누를수록 줄인다. 물방울은 누를 때마다 속도를 더하므로, 빠르게 여러 번 누르면 힘이 쌓여
     * 아이콘 모양이 무너지고 염소가 밖으로 밀려난다. 3초 안에 누른 횟수가 늘수록 1 → 0.25까지 줄인다.
     */
    val impulse: Float get() = (1f / (1f + 0.35f * (taps.size - 1).coerceAtLeast(0))).coerceAtLeast(0.25f)

    companion object {
        const val WINDOW_MS = 3000L

        /** 이 시간 안에 다시 누르면 이어서 누른 것으로 본다(ms). */
        const val STREAK_GAP_MS = 1200L

        /** 누르면 고르는 반응 그림(표정 묶음, 묶음 안 번호). */
        internal val REACTIONS: List<Pair<Mood, Int>> = listOf(Mood.SQUINT, Mood.CRY, Mood.ANGRY).flatMap { m -> (0 until faceCount(m)).map { m to it } }
    }
}

@Composable
fun rememberGoatMood(): GoatMoodState {
    val s = remember { GoatMoodState() }
    val context = LocalContext.current
    // 쉬지 않고 열 번 누르면 숨은 실험실을 연다(어느 염소를 눌러도 같다)
    LaunchedEffect(s.presses) {
        if (s.streakNow >= LabUnlock.TAPS && LabUnlock.unlock(context)) Toast.makeText(context, Copy.LAB_OPENED, Toast.LENGTH_SHORT).show()
    }
    return s
}

/**
 * 염소 캐릭터 그림 20장(2026-10-18, docs: ~/claude_workspace/develop/goat/branding/goat_girl_icons_261018).
 * 평소([Mood.CALM])는 편한 표정 가운데 랜덤, 툭툭 치면 당황([Mood.SQUINT])·울음([Mood.CRY])·화남([Mood.ANGRY]) 묶음에서 고른다.
 */
private val CALM_FACES = intArrayOf(
    R.drawable.goat_face_01, R.drawable.goat_face_02, R.drawable.goat_face_10, R.drawable.goat_face_11, R.drawable.goat_face_12,
    R.drawable.goat_face_13, R.drawable.goat_face_15, R.drawable.goat_face_16, R.drawable.goat_face_17, R.drawable.goat_face_18,
    R.drawable.goat_face_19, R.drawable.goat_face_20
)

/** 당황: 놀람(03)·갸우뚱(08)·질끈(14). */
private val STARTLED_FACES = intArrayOf(R.drawable.goat_face_03, R.drawable.goat_face_08, R.drawable.goat_face_14)

/** 울음: 울먹(04)·엉엉(05). */
private val CRY_FACES = intArrayOf(R.drawable.goat_face_04, R.drawable.goat_face_05)

/** 화남: 화남(06)·삐침(07)·어지러움(09). */
private val ANGRY_FACES = intArrayOf(R.drawable.goat_face_06, R.drawable.goat_face_07, R.drawable.goat_face_09)

/**
 * 지금 표정의 염소 그림. 캐릭터 그림([UiGoat.Style.ART])은 정사각형이라 [drawGoat]가 로고 물방울 모양으로 잘라 그리고,
 * 이전 선 그림([UiGoat.Style.CLASSIC])은 표정마다 한 장씩이다. 실루엣([UiGoat.Style.SILHOUETTE])·톱니([UiGoat.Style.GEAR])는 얼굴이 없어 한 장만 쓴다.
 */
@Composable
fun goatPainter(mood: Mood, variant: Int): Painter {
    if (UiGoat.style == UiGoat.Style.SILHOUETTE) return rememberVectorPainter(ImageVector.vectorResource(R.drawable.ic_goat_silhouette))
    if (UiGoat.style == UiGoat.Style.GEAR) return rememberVectorPainter(ImageVector.vectorResource(R.drawable.ic_goat_gear))
    if (UiGoat.style == UiGoat.Style.CLASSIC) {
        val res = when (mood) {
            Mood.CALM -> R.drawable.ic_goat
            Mood.SQUINT -> R.drawable.ic_goat_squint
            Mood.CRY -> R.drawable.ic_goat_cry
            Mood.ANGRY -> R.drawable.ic_goat_angry
        }
        return rememberVectorPainter(ImageVector.vectorResource(res))
    }
    val faces = faces(mood)
    return painterResource(faces[variant % faces.size])
}

/**
 * 염소 아이콘 테두리(시안 4 '물방울 고리', 2026-10-23): 원 모양 로고 물방울의 바깥으로 테마 잉크색 고리를 그린다. 고리의 바깥 가장자리는
 * 두께가 물결처럼 바뀌며 [phase]에 따라 계속 천천히 일렁이고, 안쪽은 물방울 외곽선을 따라가 누르거나 출렁일 때 함께 움직인다.
 * 물방울을 채우기 전에(뒤에) 불러야 안쪽이 가려져 바깥 고리만 보인다.
 */
fun DrawScope.drawGoatRing(clip: Path, color: Color, logoS: Float, phase: Float, kick: Float = 0f) {
    val pm = PathMeasure().apply { setPath(clip, true) }
    val len = pm.length
    if (len <= 0f) return
    val n = 120
    val pts = ArrayList<Offset>(n)
    var cx = 0f
    var cy = 0f
    for (i in 0 until n) {
        val p = pm.getPosition(len * i / n)
        cx += p.x
        cy += p.y
        pts += p
    }
    cx /= n
    cy /= n
    val outer = Path()
    for (i in 0 until n) {
        val u = i.toFloat() / n
        val t = pm.getTangent(len * u)
        val p = pts[i]
        // 바깥(중심 반대쪽)을 향하는 법선
        var nx = -t.y
        var ny = t.x
        if (nx * (p.x - cx) + ny * (p.y - cy) < 0f) {
            nx = -nx
            ny = -ny
        }
        // 시안 4의 두께: 기본 약 7%, 세 번·다섯 번 굽이치는 물결을 겹쳐 천천히 돈다
        // 위상 배수는 정수(1·2)여야 한 바퀴(2π)가 돌아 처음으로 이어질 때 모양이 튀지 않는다(1.3배였을 때 7초마다 뚝 끊겼다)
        // 누르면 [kick]만큼 물결이 커지고, 큰 물결 하나(두 번 굽이침)가 더해져 꿀렁인다. kick은 스프링이라 음수로도 넘어가며 출렁인다
        val k = kick.coerceIn(-1.5f, 1.5f)
        val w = logoS * (
            0.07f +
                (0.022f * sin(u * 6f * PI.toFloat() + phase) + 0.013f * sin(u * 10f * PI.toFloat() + 1f - phase * 2f)) * (1f + 1.6f * abs(k)) +
                0.05f * k * sin(u * 4f * PI.toFloat() + phase * 3f)
            // 비율끼리 비교한다(로고 크기를 곱하기 전 값): 너무 얇아져 끊기지 않게 최소 1.5%
            ).coerceAtLeast(0.015f)
        val x = p.x + nx * w
        val y = p.y + ny * w
        if (i == 0) outer.moveTo(x, y) else outer.lineTo(x, y)
    }
    outer.close()
    drawPath(outer, color)
}

/**
 * 염소 테두리의 움직임: 도는 위상([phase], 7초에 한 바퀴)과 눌렀을 때의 꿀렁임([kick], 스프링으로 출렁이며 0으로 돌아옴).
 * 위상은 화면에 들어온 뒤(또는 누른 뒤) [RING_SPIN_MS] 동안만 돌고 천천히 멈춘다. 늘 보이는 장식이 계속 돌면 쉬는 동안에도
 * 매 프레임 다시 그려 저사양 폰에서 다른 움직임이 버벅인다(1.61.3 실측: 홈이 쉬는 동안 모든 프레임을 그림).
 */
class GoatRingState(private val scope: CoroutineScope) {
    val kickAnim = Animatable(0f)
    var phase by mutableFloatStateOf(0f)
        internal set
    val kick: Float get() = kickAnim.value

    /** 누를 때마다 늘어 위상을 다시 돌린다. */
    internal var wake by mutableIntStateOf(0)

    /** 눌렀을 때: 크게 부풀었다가 덜 감쇠된 스프링으로 몇 번 출렁이며 잦아든다. */
    fun poke() {
        wake++
        scope.launch {
            kickAnim.snapTo(1.4f)
            kickAnim.animateTo(0f, spring(dampingRatio = 0.22f, stiffness = 90f))
        }
    }
}

/** 테두리 위상이 도는 시간(들어오거나 누른 뒤). 그 뒤 [RING_STOP_MS] 동안 느려지며 멈춘다. */
private const val RING_SPIN_MS = 6_000L
private const val RING_STOP_MS = 1_200L
private const val RING_PERIOD_MS = 7_000f

/**
 * [GoatRingState]를 만든다. 위상은 실제 시간으로 끊김 없이 돌다가 [RING_SPIN_MS] 뒤 느려지며 멈추고, 누르면 다시 돈다.
 * 동작 줄이기가 켜져 있거나 [active]가 아니면 멈춘다.
 * 닫힌 사이드바의 머리글도 늘 구성돼 있어, 멈추지 않으면 어느 화면에서든 쉬는 동안 매 프레임 다시 그렸다(1.24.8 점검).
 */
@Composable
fun rememberGoatRing(active: Boolean = true): GoatRingState {
    val reduce = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val ring = remember { GoatRingState(scope) }
    LaunchedEffect(reduce, active, ring.wake) {
        if (reduce) {
            ring.phase = 0f
            return@LaunchedEffect
        }
        if (!active) return@LaunchedEffect
        val full = (2 * PI).toFloat()
        var last = withFrameNanos { it }
        var elapsed = 0L
        while (elapsed < RING_SPIN_MS + RING_STOP_MS) {
            val now = withFrameNanos { it }
            val dtMs = (now - last) / 1_000_000L
            last = now
            elapsed += dtMs
            // 도는 동안은 같은 속도, 멈출 때는 속도를 1 → 0으로 부드럽게 줄인다(위상이 튀지 않게 속도를 적분)
            val speed = if (elapsed <= RING_SPIN_MS) 1f else (1f - (elapsed - RING_SPIN_MS) / RING_STOP_MS.toFloat()).coerceIn(0f, 1f).let { it * it }
            ring.phase = (ring.phase + dtMs / RING_PERIOD_MS * full * speed) % full
        }
    }
    return ring
}

/**
 * 로고 물방울 안에 염소를 그린다. [clip]은 로고 물방울 모양, (logoX, logoY)는 그 중심, (dropX, dropY)는 안쪽 방울 중심, [logoS]는 로고 크기.
 * 캐릭터 그림은 물방울보다 넉넉히 크게 그리고 안쪽 방울을 절반 이하로만 따라가게 해, 끌거나 출렁여도 가장자리에 빈 곳이 생기지 않는다.
 * 이전 선 그림은 예전처럼 안쪽 방울 중심을 그대로 따라가며 고개를 갸웃한다(배경이 투명해 자르지 않는다).
 * 실루엣·톱니도 안쪽 방울을 따라가지만, 옆으로 긴 몸의 뿔·발굽이 둥근 상자 밖으로 나가지 않게 물방울 모양으로 자른다.
 */
fun DrawScope.drawGoat(goat: Painter, clip: Path, logoX: Float, logoY: Float, dropX: Float, dropY: Float, logoS: Float) {
    val tilt = ((dropX - logoX) / logoS * 40f).coerceIn(-14f, 14f)
    if (UiGoat.style == UiGoat.Style.CLASSIC) {
        val gs = logoS * 0.98f
        rotate(tilt, Offset(dropX, dropY)) {
            translate(dropX - gs / 2, dropY - gs / 2) { with(goat) { draw(Size(gs, gs)) } }
        }
        return
    }
    if (UiGoat.style == UiGoat.Style.SILHOUETTE || UiGoat.style == UiGoat.Style.GEAR) {
        val gs = logoS * 0.92f
        clipPath(clip) {
            rotate(tilt * 0.5f, Offset(dropX, dropY)) {
                translate(dropX - gs / 2, dropY - gs / 2) { with(goat) { draw(Size(gs, gs)) } }
            }
        }
        return
    }
    val gs = logoS * 1.25f
    clipPath(clip) {
        val gx = logoX + (dropX - logoX) * 0.35f
        val gy = logoY + (dropY - logoY) * 0.35f
        rotate(tilt * 0.5f, Offset(gx, gy)) {
            translate(gx - gs / 2, gy - gs / 2) { with(goat) { draw(Size(gs, gs)) } }
        }
    }
}

private fun faces(mood: Mood) = when (mood) {
    Mood.CALM -> CALM_FACES
    Mood.SQUINT -> STARTLED_FACES
    Mood.CRY -> CRY_FACES
    Mood.ANGRY -> ANGRY_FACES
}

internal fun faceCount(mood: Mood) = faces(mood).size

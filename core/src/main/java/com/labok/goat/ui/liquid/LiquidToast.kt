package com.labok.goat.ui.liquid

import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.labok.goat.ui.liquid.Text
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** 액체 토스트(원본 toast): 아래에서 방울처럼 솟아 출렁이며 나타나는 잉크색 알약. 긴 글은 자르지 않고 줄을 바꿔 끝까지 보인다(원본 웹 UI 다음 판). */
@Composable
fun LiquidToast(text: String, action: String? = null, onAction: () -> Unit = {}) {
    val c = LocalLiquid.current
    val reduce = LocalReduceMotion.current
    val sx = remember { Animatable(0.6f) }
    val sy = remember { Animatable(0.6f) }
    LaunchedEffect(text) {
        coroutineScope {
            launch { sx.animateTo(1f, Springs.pop(reduce)) }
            launch { sy.animateTo(1f, Springs.water(reduce)) }
        }
    }
    // 화면 읽기(TalkBack)가 토스트 문구를 바로 읽도록 알림 영역으로 표시한다(시스템 토스트와 같게, 261211 접근성 점검)
    Box(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 18.dp).semantics { liveRegion = LiveRegionMode.Polite }, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .wrapContentWidth()
                .graphicsLayer {
                    scaleX = sx.value
                    scaleY = sy.value
                }
                .background(c.ink, SmoothShape(22.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // 되돌릴 수 있는 동작이면 오른쪽에 [실행 취소] 같은 글자 단추를 붙인다(확인창 대신 되돌리기, B묶음 261211)
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text, color = c.onInk, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f, fill = false))
                if (action != null) {
                    Text(
                        action,
                        color = c.onInk,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onAction)
                            .padding(vertical = 12.dp, horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

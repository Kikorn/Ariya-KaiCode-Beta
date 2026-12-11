package com.example.ariya

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

// ---------- หน้าโหลดตอนเปิดแอป ----------
// พื้นหลังดำทั้งจอ + วิดีโอโลโก้อยู่กลางจอ พอครบเวลาก็จางหายไปเผยหน้าแอป
//
// วิธีใช้: ครอบหน้าแอปทั้งหมดด้วย AriyaSplashHost { ... }
//   minShowMillis = โลโก้ค้างบนจออย่างน้อยกี่ ms (นับจากเฟรมแรกของวิดีโอ)
//   ready         = ถ้ามีงานโหลดจริง (เช่น เช็คล็อกอิน/เรียก API) ให้ส่ง false ไว้ก่อน
//                   พอเสร็จค่อยเปลี่ยนเป็น true หน้าโหลดจะหายไปเอง
//                   (ถ้าไม่มีงานโหลดก็ไม่ต้องส่ง ใช้ค่าเริ่มต้นได้เลย)
@Composable
fun AriyaSplashHost(
    ready: Boolean = true,
    minShowMillis: Long = 2800L,
    content: @Composable () -> Unit,
) {
    // เสร็จแล้วจำไว้ (หมุนจอ/สร้างหน้าใหม่ จะไม่โชว์หน้าโหลดซ้ำ)
    var splashDone by rememberSaveable { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    var frameShown by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val readyNow by rememberUpdatedState(ready)

    LaunchedEffect(splashDone) {
        if (splashDone) return@LaunchedEffect
        // รอวิดีโอขึ้นเฟรมแรก (รอไม่เกิน 1.5 วิ ถ้าเล่นไม่ได้ก็ไม่ค้างหน้าดำ)
        withTimeoutOrNull(1500L) { snapshotFlow { frameShown || failed }.first { it } }
        delay(if (failed) 600L else minShowMillis)
        snapshotFlow { readyNow }.first { it }
        leaving = true
    }

    val splashAlpha by animateFloatAsState(
        targetValue = if (leaving) 0f else 1f,
        animationSpec = tween(650),
        label = "splashAlpha",
        finishedListener = { if (it == 0f) splashDone = true },
    )

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // หน้าแอปจะถูกสร้างตอนหน้าโหลดเริ่มจาง (ไม่โหลดวิดีโอ 2 ตัวพร้อมกันตั้งแต่แรก)
        if (leaving || splashDone) content()

        if (!splashDone) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = splashAlpha }
                    .background(Color.Black)
                    .pointerInput(Unit) {}, // กันแตะทะลุไปโดนหน้าแอปข้างล่าง
                contentAlignment = Alignment.Center,
            ) {
                AriyaLogoVideo(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .widthIn(max = 360.dp)
                        .aspectRatio(1f),
                    onFirstFrame = { frameShown = true },
                    onError = { failed = true },
                )
            }
        }
    }
}

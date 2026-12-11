package com.example.ariya

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// ---------- เอฟเฟกต์แตะน้ำ ----------
// วิธีใช้: ครอบหน้าจอทั้งหมดด้วย WaterRippleLayer { ... }  แตะตรงไหนก็มีวงน้ำกระจายออกจากจุดนั้น
// เลเยอร์นี้ "ดูอย่างเดียว" ไม่แย่งการแตะ ปุ่ม / ช่องกรอก / การเลื่อนหน้าจอใช้งานได้ปกติ

private const val MaxRipples = 12

/** วงน้ำ 1 ครั้ง: เก็บจุดที่แตะ + เวลาของแอนิเมชัน (0 → 1) */
private class TouchRipple(val origin: Offset) {
    val time = Animatable(0f)
}

/** วงแหวน 1 ชั้นในหนึ่งครั้งที่แตะ: เริ่มช้ากว่าวงนอก / ขนาดเล็กลง / จางกว่า */
private class RingSpec(val delay: Float, val sizeFactor: Float, val alpha: Float)

private val Rings = listOf(
    RingSpec(delay = 0.00f, sizeFactor = 1.00f, alpha = 0.34f),
    RingSpec(delay = 0.12f, sizeFactor = 0.72f, alpha = 0.24f),
    RingSpec(delay = 0.24f, sizeFactor = 0.46f, alpha = 0.15f),
)

// พุ่งออกเร็วตอนแรก แล้วค่อย ๆ ชะลอ เหมือนคลื่นน้ำ
private val SpreadEasing = CubicBezierEasing(0.18f, 0.72f, 0.24f, 1f)

@Composable
fun WaterRippleLayer(
    modifier: Modifier = Modifier.fillMaxSize(),
    color: Color = Color(0xFFEAF2F8),   // ขาวอมฟ้าจาง ๆ ให้ความรู้สึกเป็นน้ำ (ปรับเป็นสีอื่นได้)
    maxRadius: Dp = 110.dp,            // วงนอกสุดกระจายไปไกลสุดเท่าไหร่
    durationMillis: Int = 1500,        // ยิ่งมากยิ่งช้า/ละมุน
    content: @Composable () -> Unit,
) {
    val ripples = remember { mutableStateListOf<TouchRipple>() }
    val scope = rememberCoroutineScope()

    Box(
        modifier.pointerInput(durationMillis) {
            awaitPointerEventScope {
                while (true) {
                    // ดักดูตั้งแต่ขาลง (Initial) และไม่ consume จึงไม่กระทบ child ข้างใน
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    for (change in event.changes) {
                        if (!change.changedToDownIgnoreConsumed()) continue
                        val ripple = TouchRipple(change.position)
                        if (ripples.size >= MaxRipples) ripples.removeAt(0)
                        ripples.add(ripple)
                        scope.launch {
                            ripple.time.animateTo(1f, tween(durationMillis, easing = LinearEasing))
                            ripples.remove(ripple)
                        }
                    }
                }
            }
        }
    ) {
        content()

        // วาดทับด้านบนสุด แยก layer ของตัวเอง เพื่อไม่ให้ทั้งหน้าจอถูกวาดใหม่ทุกเฟรม
        Canvas(Modifier.matchParentSize().graphicsLayer { }) {
            val maxR = maxRadius.toPx()
            ripples.forEach { drawRipple(it.origin, it.time.value, maxR, color) }
        }
    }
}

private fun DrawScope.drawRipple(origin: Offset, t: Float, maxRadius: Float, color: Color) {
    // 1) แสงนุ่ม ๆ ตรงจุดที่แตะ หายไปเร็ว
    val glow = (1f - t / 0.35f).coerceIn(0f, 1f)
    if (glow > 0f) {
        val glowRadius = maxRadius * 0.28f
        drawCircle(
            brush = Brush.radialGradient(
                0f to color.copy(alpha = 0.16f * glow * glow),
                1f to color.copy(alpha = 0f),
                center = origin,
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = origin,
        )
    }

    // 2) วงน้ำหลายชั้น ไล่กันออกไป
    for (ring in Rings) {
        val local = ((t - ring.delay) / (1f - ring.delay)).coerceIn(0f, 1f)
        if (local <= 0f) continue

        val radius = maxRadius * ring.sizeFactor * SpreadEasing.transform(local)
        val fadeIn = (local / 0.10f).coerceIn(0f, 1f)       // ค่อย ๆ ปรากฏ ไม่ผุดขึ้นมาทันที
        val fadeOut = (1f - local) * (1f - local)           // แล้วค่อย ๆ จางหาย
        val alpha = ring.alpha * fadeIn * fadeOut
        if (alpha < 0.002f || radius < 1f) continue

        // ขอบวงฟุ้งนุ่ม ๆ และฟุ้งกว้างขึ้นเรื่อย ๆ ตามที่คลื่นแผ่ออก
        val softness = maxRadius * (0.045f + 0.040f * local)
        val outer = radius + softness
        val inner = (radius - softness).coerceAtLeast(0f)
        drawCircle(
            brush = Brush.radialGradient(
                0f to color.copy(alpha = 0f),
                (inner / outer) to color.copy(alpha = 0f),
                (radius / outer) to color.copy(alpha = alpha),
                1f to color.copy(alpha = 0f),
                center = origin,
                radius = outer,
            ),
            radius = outer,
            center = origin,
        )

        // เส้นบาง ๆ คมนิดหน่อยตรงขอบ เหมือนผิวน้ำ
        drawCircle(
            color = color.copy(alpha = alpha * 0.5f),
            radius = radius,
            center = origin,
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

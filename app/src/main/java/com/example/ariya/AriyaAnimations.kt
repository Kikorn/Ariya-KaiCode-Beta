package com.example.ariya

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---------- ตัวคุมเอฟเฟกต์ระเบิดแสงเมื่อกดปุ่ม ----------
private const val MaxActiveBursts = 6
private val ShockwaveEasing = CubicBezierEasing(0.16f, 0.84f, 0.30f, 1f)

internal class SparkSpec(
    val perimeterT: Float, // ตำแหน่งเริ่มต้นรอบขอบปุ่ม (0..1)
    val angleRad: Float,
    val distanceFactor: Float,
    val radiusDp: Float,
    val hasTrail: Boolean,
    val iceTint: Boolean,
)

internal class ButtonBurst(
    val bounds: Rect,
    val tapOffset: Offset?,
    val sparks: List<SparkSpec>,
) {
    val progress = Animatable(0f)
}

@Stable
class AriyaActionBurstController(private val scope: CoroutineScope) {
    internal val bursts = mutableStateListOf<ButtonBurst>()
    val resonance = Animatable(0f)
    var overlayCoords by mutableStateOf<LayoutCoordinates?>(null)

    fun trigger(bounds: Rect, tapOffset: Offset? = null) {
        val seed = (System.nanoTime() and 0xFFFF).toInt()
        val sparks = List(18) { i ->
            val h1 = ((seed * 31 + i * 97) % 1000) / 1000f
            val h2 = ((seed * 17 + i * 193) % 1000) / 1000f
            val h3 = ((seed * 53 + i * 131) % 1000) / 1000f
            val baseAngle = (i.toFloat() / 18f) * (2f * PI.toFloat()) + (h1 - 0.5f) * 0.28f
            SparkSpec(
                perimeterT = (i.toFloat() / 18f + h2 * 0.05f) % 1f,
                angleRad = baseAngle,
                distanceFactor = 0.65f + h3 * 0.70f,
                radiusDp = 1.4f + h2 * 1.9f,
                hasTrail = i % 2 == 0,
                iceTint = i % 3 == 0,
            )
        }
        val burst = ButtonBurst(bounds = bounds, tapOffset = tapOffset, sparks = sparks)
        if (bursts.size >= MaxActiveBursts) bursts.removeAt(0)
        bursts.add(burst)

        scope.launch {
            burst.progress.animateTo(1f, tween(durationMillis = 780, easing = LinearEasing))
            bursts.remove(burst)
        }
        scope.launch {
            resonance.stop()
            resonance.animateTo(1f, tween(durationMillis = 120, easing = FastOutSlowInEasing))
            resonance.animateTo(0f, tween(durationMillis = 760, easing = FastOutSlowInEasing))
        }
    }
}

val LocalAriyaBurstController = compositionLocalOf<AriyaActionBurstController?> { null }

@Composable
fun rememberAriyaBurstController(scope: CoroutineScope): AriyaActionBurstController {
    return remember(scope) { AriyaActionBurstController(scope) }
}

// ---------- พื้นหลังเคลื่อนไหว (ออโรร่ามืด + ลำแสงเฉียง + ละอองแสงลอย) ----------
private class DustParticleSpec(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val alpha: Float,
    val swayAmpDp: Float,
    val swayFreq: Float,
    val twinkleOffset: Float,
    val hasGlow: Boolean,
)

private val DustParticles: List<DustParticleSpec> = List(28) { i ->
    val f1 = ((i * 73 + 19) % 100) / 100f
    val f2 = ((i * 41 + 57) % 100) / 100f
    val f3 = ((i * 89 + 11) % 100) / 100f
    DustParticleSpec(
        xFraction = 0.04f + f1 * 0.92f,
        yOffset = f2,
        speed = if (i % 3 == 0) 2f else 1f, // จำนวนเต็มเพื่อให้วนลูปไร้รอยต่อ
        radiusDp = 0.9f + f3 * 1.6f,
        alpha = 0.14f + f2 * 0.34f,
        swayAmpDp = 6f + f1 * 14f,
        swayFreq = (1 + (i % 3)).toFloat(),
        twinkleOffset = f3 * 2f * PI.toFloat(),
        hasGlow = i % 4 == 0,
    )
}

@Composable
fun AriyaAnimatedBackground(
    resonanceProvider: () -> Float = { 0f },
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val transition = rememberInfiniteTransition(label = "ariyaBackground")

    val driftPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bgDrift",
    )

    val beamPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bgBeam",
    )

    val particlePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bgParticles",
    )

    Canvas(modifier.graphicsLayer { }) {
        val w = size.width
        val h = size.height
        val resonance = resonanceProvider()

        // 1) พื้นหลังไล่เฉดดำลุ่มลึก
        drawRect(
            Brush.verticalGradient(
                0f to Color(0xFF0A0A0B),
                0.48f to Color(0xFF111214),
                1f to Color(0xFF070708),
            )
        )

        // 2) แสงเรืองด้านซ้าย (ขยับลอยขึ้นลงและหายใจช้า ๆ + ตอบสนองเมื่อกดปุ่ม)
        val leftY = h * (0.48f + 0.08f * sin(driftPhase))
        val leftAlphaBoost = 1f + resonance * 0.35f
        val leftR = h * (0.94f + 0.06f * cos(driftPhase))
        scale(scaleX = 0.28f + 0.03f * sin(driftPhase), scaleY = 1f, pivot = Offset(0f, leftY)) {
            drawCircle(
                brush = Brush.radialGradient(
                    0f to Color(0xFF42464D).copy(alpha = (0.62f * leftAlphaBoost).coerceAtMost(0.95f)),
                    0.55f to Color(0xFF202226).copy(alpha = 0.44f),
                    1f to Color(0xFF0C0C0C).copy(alpha = 0f),
                    center = Offset(0f, leftY),
                    radius = leftR,
                ),
                radius = leftR,
                center = Offset(0f, leftY),
            )
        }

        // 3) แสงออโรร่าเงินจาง ๆ ฝั่งขวาบน (ลอยสวนทางกับฝั่งซ้าย)
        val rightCenter = Offset(
            x = w * (0.88f + 0.07f * cos(driftPhase)),
            y = h * (0.20f + 0.06f * sin(driftPhase + 1.4f)),
        )
        val rightR = w * 0.85f
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color(0xFF39424E).copy(alpha = 0.26f + resonance * 0.16f),
                0.55f to Color(0xFF1A1D22).copy(alpha = 0.14f),
                1f to Color.Transparent,
                center = rightCenter,
                radius = rightR,
            ),
            radius = rightR,
            center = rightCenter,
        )

        // 4) แสงเรืองหลังโลโก้ด้านบน
        val haloCenter = Offset(w * 0.5f, 168.dp.toPx())
        val haloR = 210.dp.toPx() * (1f + 0.04f * sin(driftPhase * 2f) + resonance * 0.08f)
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color(0xFFEAF2F8).copy(alpha = 0.07f + 0.02f * cos(driftPhase * 2f) + resonance * 0.08f),
                0.55f to Color(0xFF343840).copy(alpha = 0.09f),
                1f to Color.Transparent,
                center = haloCenter,
                radius = haloR,
            ),
            radius = haloR,
            center = haloCenter,
        )

        // 5) ลำแสงเฉียงนุ่ม ๆ เลื่อนผ่านพื้นหลังเป็นจังหวะ
        val beamSweep = -0.35f + beamPhase * 1.7f
        val beamX = w * beamSweep
        val beamWidth = w * 0.45f
        rotate(degrees = -22f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            drawRect(
                brush = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.5f to Color(0xFFEAF2F8).copy(alpha = 0.032f + resonance * 0.025f),
                    1f to Color.Transparent,
                    startX = beamX - beamWidth,
                    endX = beamX + beamWidth,
                ),
                topLeft = Offset(beamX - beamWidth, -h * 0.4f),
                size = Size(beamWidth * 2f, h * 1.8f),
            )
        }

        // 6) ละอองแสงสีเงินลอยขึ้นช้า ๆ พร้อมระยิบระยับ
        val twoPi = (2.0 * PI).toFloat()
        for (p in DustParticles) {
            val rawY = (p.yOffset - particlePhase * p.speed)
            val wrappedY = ((rawY % 1f) + 1f) % 1f
            val py = wrappedY * h
            val px = p.xFraction * w + sin(particlePhase * twoPi * p.swayFreq + p.twinkleOffset) * p.swayAmpDp.dp.toPx()

            // จางเข้า-ออกที่ขอบบน/ล่างของจอ และกระพริบนุ่ม ๆ
            val edgeFade = (wrappedY / 0.12f).coerceIn(0f, 1f) * ((1f - wrappedY) / 0.12f).coerceIn(0f, 1f)
            val twinkle = 0.55f + 0.45f * sin(driftPhase * 2f + p.twinkleOffset)
            val alpha = p.alpha * edgeFade * twinkle
            if (alpha < 0.01f) continue

            val r = p.radiusDp.dp.toPx()
            val pos = Offset(px, py)
            if (p.hasGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color(0xFFEAF2F8).copy(alpha = alpha * 0.55f),
                        1f to Color.Transparent,
                        center = pos,
                        radius = r * 4.5f,
                    ),
                    radius = r * 4.5f,
                    center = pos,
                )
            }
            drawCircle(
                color = Color(0xFFF3F6FA).copy(alpha = alpha),
                radius = r,
                center = pos,
            )
        }
    }
}

// ---------- วงแหวนรอบโลโก้แบบเคลื่อนไหว + เส้นแสงโคจร ----------
@Composable
fun AriyaAnimatedRings(
    logoCenterY: Dp,
    resonanceProvider: () -> Float = { 0f },
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "ariyaRings")
    val pulsePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringPulse",
    )
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringOrbit",
    )

    Canvas(modifier.graphicsLayer { }) {
        val cx = size.width / 2f
        val cy = logoCenterY.toPx()
        val resonance = resonanceProvider()
        val ringRadii = listOf(158.5f, 134.5f, 110.5f, 86.5f)

        ringRadii.forEachIndexed { idx, r ->
            val phase = pulsePhase - idx * 0.65f
            val wave = sin(phase)
            val rp = (r + wave * 2.4f + resonance * (4.5f - idx * 0.7f)).dp.toPx()
            val alphaBoost = 1f + wave * 0.22f + resonance * 0.65f

            drawCircle(
                brush = Brush.verticalGradient(
                    0f to Color(0xFF6B7078).copy(alpha = (0.38f * alphaBoost).coerceAtMost(0.85f)),
                    0.53f to Color(0xFF55585E).copy(alpha = (0.18f * alphaBoost).coerceAtMost(0.45f)),
                    1f to Color(0xFF383838).copy(alpha = 0f),
                    startY = cy - rp - 0.5f.dp.toPx(),
                    endY = cy + rp + 0.5f.dp.toPx(),
                ),
                radius = rp,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // เส้นแสงโคจรบาง ๆ บนวงแหวนที่ 1 และ 3
        val outerR = (158.5f + sin(pulsePhase) * 2.4f + resonance * 4.5f).dp.toPx()
        drawArc(
            color = Color(0xFFEAF2F8).copy(alpha = 0.28f + resonance * 0.42f),
            startAngle = orbitAngle,
            sweepAngle = 42f,
            useCenter = false,
            topLeft = Offset(cx - outerR, cy - outerR),
            size = Size(outerR * 2f, outerR * 2f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )

        val innerR = (110.5f + sin(pulsePhase - 1.3f) * 2.4f + resonance * 3.1f).dp.toPx()
        drawArc(
            color = Color(0xFFDCE6F2).copy(alpha = 0.22f + resonance * 0.35f),
            startAngle = -orbitAngle * 1.4f + 120f,
            sweepAngle = 34f,
            useCenter = false,
            topLeft = Offset(cx - innerR, cy - innerR),
            size = Size(innerR * 2f, innerR * 2f),
            style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

// ---------- เลเยอร์วาดคลื่นกระแทก + ประกายแสงเมื่อกดปุ่ม ----------
@Composable
fun AriyaActionBurstOverlay(
    controller: AriyaActionBurstController,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    Canvas(
        modifier
            .onGloballyPositioned { controller.overlayCoords = it }
            .graphicsLayer { }
    ) {
        for (burst in controller.bursts) {
            val t = burst.progress.value
            val rect = burst.bounds
            val baseCorner = 12.dp.toPx()

            // 1) แสงวาบจุดสัมผัส
            if (t < 0.42f) {
                val flashP = (t / 0.42f).coerceIn(0f, 1f)
                val flashCenter = burst.tapOffset ?: rect.center
                val flashR = (rect.width * 0.45f) * (0.35f + 0.85f * ShockwaveEasing.transform(flashP))
                val flashAlpha = (1f - flashP) * (1f - flashP) * 0.48f
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color.White.copy(alpha = flashAlpha),
                        0.5f to Color(0xFFDCEEFF).copy(alpha = flashAlpha * 0.45f),
                        1f to Color.Transparent,
                        center = flashCenter,
                        radius = flashR,
                    ),
                    radius = flashR,
                    center = flashCenter,
                )
            }

            // 2) คลื่นกรอบแสงขยายตัวรอบปุ่ม (2 ชั้น)
            val p1 = ShockwaveEasing.transform((t / 0.85f).coerceIn(0f, 1f))
            val alpha1 = (1f - p1) * (1f - p1) * 0.72f
            if (alpha1 > 0.01f) {
                val expand1 = 26.dp.toPx() * p1
                val cr1 = baseCorner + expand1 * 0.55f
                drawRoundRect(
                    color = Color(0xFFF5F8FC).copy(alpha = alpha1),
                    topLeft = Offset(rect.left - expand1, rect.top - expand1 * 0.65f),
                    size = Size(rect.width + expand1 * 2f, rect.height + expand1 * 1.3f),
                    cornerRadius = CornerRadius(cr1, cr1),
                    style = Stroke(width = (2.4f - 1.4f * p1).dp.toPx()),
                )
            }

            if (t > 0.10f) {
                val p2 = ShockwaveEasing.transform(((t - 0.10f) / 0.90f).coerceIn(0f, 1f))
                val alpha2 = (1f - p2) * (1f - p2) * 0.46f
                if (alpha2 > 0.01f) {
                    val expand2 = 42.dp.toPx() * p2
                    val cr2 = baseCorner + expand2 * 0.55f
                    drawRoundRect(
                        color = Color(0xFFCDE5FF).copy(alpha = alpha2),
                        topLeft = Offset(rect.left - expand2, rect.top - expand2 * 0.65f),
                        size = Size(rect.width + expand2 * 2f, rect.height + expand2 * 1.3f),
                        cornerRadius = CornerRadius(cr2, cr2),
                        style = Stroke(width = (1.6f - 0.9f * p2).dp.toPx()),
                    )
                }
            }

            // 3) ประกายแสงพุ่งกระจายออกจากขอบปุ่ม
            val sparkEase = ShockwaveEasing.transform(t)
            val maxDist = 56.dp.toPx()
            val sparkFade = (1f - t) * (1f - t)
            if (sparkFade > 0.01f) {
                for (s in burst.sparks) {
                    val startPt = pointOnRectPerimeter(rect, s.perimeterT)
                    val dist = maxDist * s.distanceFactor * sparkEase
                    val dx = cos(s.angleRad) * dist
                    val dy = sin(s.angleRad) * dist - 6.dp.toPx() * t
                    val pos = Offset(startPt.x + dx, startPt.y + dy)
                    val sparkColor = if (s.iceTint) Color(0xFFD6EAFF) else Color.White

                    if (s.hasTrail) {
                        val trailLen = (14.dp.toPx() * (1f - t)).coerceAtLeast(2f)
                        val tail = Offset(
                            pos.x - cos(s.angleRad) * trailLen,
                            pos.y - sin(s.angleRad) * trailLen,
                        )
                        drawLine(
                            brush = Brush.linearGradient(
                                0f to Color.Transparent,
                                1f to sparkColor.copy(alpha = sparkFade * 0.85f),
                                start = tail,
                                end = pos,
                            ),
                            start = tail,
                            end = pos,
                            strokeWidth = (s.radiusDp * 0.95f).dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    val rPx = s.radiusDp.dp.toPx() * (1f - 0.35f * t)
                    drawCircle(
                        color = sparkColor.copy(alpha = sparkFade * 0.9f),
                        radius = rPx,
                        center = pos,
                    )
                }
            }
        }
    }
}

private fun pointOnRectPerimeter(rect: Rect, t: Float): Offset {
    val perimeter = 2f * (rect.width + rect.height)
    if (perimeter <= 0f) return rect.center
    var d = (t.coerceIn(0f, 1f)) * perimeter
    if (d <= rect.width) return Offset(rect.left + d, rect.top)
    d -= rect.width
    if (d <= rect.height) return Offset(rect.right, rect.top + d)
    d -= rect.height
    if (d <= rect.width) return Offset(rect.right - d, rect.bottom)
    d -= rect.width
    return Offset(rect.left, rect.bottom - d)
}

// ---------- เฟดจอดำสนิทตอนกดเข้าเกม / เปิดร้านค้า ----------
@Stable
class EnterGameFadeController(private val scope: CoroutineScope) {
    val fadeAlpha = Animatable(0f)
    var isFading by mutableStateOf(false)
        private set

    fun trigger(onBlackScreenReached: () -> Unit) {
        if (isFading) return
        isFading = true
        scope.launch {
            // ให้จังหวะคลื่นปุ่มกดทำงานสั้น ๆ แล้วค่อยเฟดดำสนิท
            delay(140L)
            fadeAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            )
            // ค้างมืดสนิทชั่วครู่ก่อนเปิดหน้าถัดไป
            delay(90L)
            onBlackScreenReached()
            // ถ้าเปิดไม่สำเร็จ หรือผู้ใช้สลับกลับมาภายหลัง ให้ค่อย ๆ สว่างกลับ
            delay(700L)
            fadeAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            )
            isFading = false
        }
    }
}

val LocalEnterGameFadeController = compositionLocalOf<EnterGameFadeController?> { null }

@Composable
fun AriyaBlackFadeHost(
    modifier: Modifier = Modifier.fillMaxSize(),
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val controller = remember(scope) { EnterGameFadeController(scope) }

    CompositionLocalProvider(LocalEnterGameFadeController provides controller) {
        Box(modifier) {
            content()
            if (controller.isFading) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = controller.fadeAlpha.value }
                        .background(Color.Black)
                        .pointerInput(Unit) {}
                )
            }
        }
    }
}

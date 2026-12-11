package com.example.ariya

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

// ---------- สีจากดีไซน์ ----------
private val CardTop = Color(0xFF202020)
private val CardBottom = Color(0xFF121212)
private val CardBorder = Color(0xFF363636)
private val FieldBg = Color(0xFF0E0E0E)
private val FieldBorder = Color(0xFF4F4F4F)
private val FieldBorderActive = Color(0xFFADADAD)
private val HintGray = Color(0xFFA9A9A9)
private val TextMain = Color(0xFFF4F4F4)
private val TextSub = Color(0xFFB8B8B8)

// ---------- พื้นหลัง + หัวหน้าจอ ----------
@Composable
private fun AriyaScreenFrame(content: @Composable ColumnScope.() -> Unit) {
    val scope = rememberCoroutineScope()
    val burstController = rememberAriyaBurstController(scope)

    Box(Modifier.fillMaxSize()) {
        // พื้นหลังเคลื่อนไหว: ออโรร่ามืด + ลำแสงเฉียง + ละอองแสงลอย
        AriyaAnimatedBackground(resonanceProvider = { burstController.resonance.value })

        CompositionLocalProvider(LocalAriyaBurstController provides burstController) {
            Column(
                Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                AriyaHeader(resonanceProvider = { burstController.resonance.value })
                content()
                Spacer(Modifier.height(24.dp))
            }
        }

        // เลเยอร์คลื่นกระแทก + ประกายแสงเวลากดปุ่ม (ไม่ถูกกรอบการ์ดตัด)
        AriyaActionBurstOverlay(controller = burstController)
    }
}

@Composable
private fun AriyaHeader(resonanceProvider: () -> Float = { 0f }) {
    // ศูนย์กลางโลโก้ (ใช้ร่วมกับวงแหวนให้อยู่กึ่งกลางเดียวกัน)
    val logoSize = 162.dp
    val logoTop = 76.dp
    val logoCenterY = logoTop + logoSize / 2

    val lineTransition = rememberInfiniteTransition(label = "headerLine")
    val linePulse by lineTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "linePulse",
    )

    Box(Modifier.fillMaxWidth().height(346.dp)) {
        // วงแหวน 4 วงแบบเคลื่อนไหว + เส้นแสงโคจร (วางไว้ด้านหลังโลโก้โปร่งใส)
        AriyaAnimatedRings(
            logoCenterY = logoCenterY,
            resonanceProvider = resonanceProvider,
            modifier = Modifier.matchParentSize(),
        )
        // โลโก้ภาพนิ่ง ลอยไปมาเบา ๆ
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = logoTop)
                .size(logoSize)
                .ariyaFloating()
        ) {
            Image(
                painter = painterResource(R.drawable.ariya_header_logo),
                contentDescription = "ไก่โค้ด",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = "ไก่โค้ด",
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 250.dp),
            color = Color.White,
            fontSize = 34.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
        )
        // เส้นขีดเล็ก ๆ ใต้ชื่อร้าน (เรืองแสงจังหวะหายใจ)
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 316.dp)
                .size((32f * (0.95f + 0.15f * linePulse)).dp, 1.dp)
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xFF464646).copy(alpha = 0.6f),
                        0.5f to Color(0xFFD6DDE6).copy(alpha = (0.75f * linePulse).coerceAtMost(1f)),
                        1f to Color(0xFF464646).copy(alpha = 0.6f),
                    )
                )
        )
    }
}

// ---------- การ์ด ----------
@Composable
private fun AriyaCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .padding(horizontal = 28.dp)
            .fillMaxWidth()
            .shadow(24.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
            .border(
                1.dp,
                Brush.verticalGradient(
                    0f to Color(0xFF484B52),
                    0.35f to CardBorder,
                    1f to Color(0xFF282828),
                ),
                shape,
            )
            .padding(20.dp),
        content = content,
    )
}

// ---------- ปุ่มหลัก (สีขาวเงิน + ลูกศรขวา + แอนิเมชันกดและแสงสะท้อน) ----------
@Composable
private fun PrimaryButton(
    text: String,
    enabled: Boolean = true,
    loading: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val burstController = LocalAriyaBurstController.current
    val scope = rememberCoroutineScope()

    var buttonCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var lastTapLocal by remember { mutableStateOf<Offset?>(null) }
    val clickSheen = remember { Animatable(1f) }

    // ย่อเด้งแบบสปริงเมื่อกด
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.952f else 1f,
        animationSpec = spring(
            dampingRatio = 0.52f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "primaryBtnScale",
    )

    // แสงสว่างรอบปุ่มตอนกดหรือกำลังโหลด
    val pressGlow by animateFloatAsState(
        targetValue = when {
            loading -> 0.85f
            pressed && enabled -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = if (pressed) 90 else 260),
        label = "primaryBtnGlow",
    )

    // ลูกศรเลื่อนไปด้านหน้าตอนกด
    val arrowOffset by animateDpAsState(
        targetValue = if (pressed && enabled) 5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "primaryArrowOffset",
    )

    // แสงเงาเงินวิบวับพาดผ่านปุ่มเรื่อย ๆ + แสงสแกนตอนโหลด
    val infiniteTransition = rememberInfiniteTransition(label = "primaryBtnInfinite")
    val ambientSheen by infiniteTransition.animateFloat(
        initialValue = -0.55f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambientSheen",
    )
    val loadingScan by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "loadingScan",
    )

    val triggerClickVisuals: () -> Unit = {
        val overlay = burstController?.overlayCoords
        val btn = buttonCoords
        if (burstController != null && overlay != null && overlay.isAttached && btn != null && btn.isAttached) {
            val rect = overlay.localBoundingBoxOf(btn, clipBounds = false)
            val tapInOverlay = lastTapLocal?.let { rect.topLeft + it }
            burstController.trigger(rect, tapInOverlay)
        }
        scope.launch {
            clickSheen.snapTo(0f)
            clickSheen.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
        onClick()
    }

    Box(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .onGloballyPositioned { buttonCoords = it }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled || loading) 1f else 0.72f
            }
            .shadow(
                elevation = (10f + 12f * pressGlow).dp,
                shape = shape,
                ambientColor = Color(0xFFD6E8FF),
                spotColor = Color(0xFFFFFFFF),
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    0f to if (pressed) Color(0xFFFFFFFF) else Color(0xFFFDFDFD),
                    0.57f to if (pressed) Color(0xFFF2F5F8) else Color(0xFFEAEAEA),
                    1f to if (pressed) Color(0xFFDEE2E8) else Color(0xFFD5D5D5),
                )
            )
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        for (change in event.changes) {
                            if (change.changedToDownIgnoreConsumed()) {
                                lastTapLocal = change.position
                            }
                        }
                    }
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = triggerClickVisuals,
            )
    ) {
        // เลเยอร์แสงเงาสะท้อน + วงสัมผัส + แสงสแกนตอนกด/โหลด
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // 1) แสงสะท้อนโลหะเงินพาดเฉียงอัตโนมัติ
            if (ambientSheen in -0.45f..1.45f) {
                val sheenX = w * ambientSheen
                val bandW = w * 0.28f
                rotate(degrees = 20f, pivot = Offset(sheenX, h * 0.5f)) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to Color.Transparent,
                            0.5f to Color.White.copy(alpha = 0.42f),
                            1f to Color.Transparent,
                            startX = sheenX - bandW,
                            endX = sheenX + bandW,
                        ),
                        topLeft = Offset(sheenX - bandW, -h),
                        size = Size(bandW * 2f, h * 3f),
                    )
                }
            }

            // 2) ลำแสงเลเซอร์พุ่งเร็วเมื่อกดปุ่ม
            val burstT = clickSheen.value
            if (burstT in 0.001f..0.999f) {
                val sx = w * (-0.3f + 1.6f * burstT)
                val bandW = w * 0.34f
                val alpha = sin(burstT * PI.toFloat()) * 0.78f
                rotate(degrees = 18f, pivot = Offset(sx, h * 0.5f)) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to Color.Transparent,
                            0.5f to Color.White.copy(alpha = alpha),
                            1f to Color.Transparent,
                            startX = sx - bandW,
                            endX = sx + bandW,
                        ),
                        topLeft = Offset(sx - bandW, -h),
                        size = Size(bandW * 2f, h * 3f),
                    )
                }
            }

            // 3) แสงวาบตรงจุดที่นิ้วกดค้าง
            if (pressGlow > 0.01f && !loading) {
                val center = lastTapLocal ?: Offset(w * 0.5f, h * 0.5f)
                val r = w * 0.55f
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color.White.copy(alpha = 0.55f * pressGlow),
                        0.55f to Color(0xFFD6EAFF).copy(alpha = 0.22f * pressGlow),
                        1f to Color.Transparent,
                        center = center,
                        radius = r,
                    ),
                    radius = r,
                    center = center,
                )
            }

            // 4) เส้นแสงสแกนด้านล่างระหว่างโหลด
            if (loading) {
                val scanX = w * loadingScan
                val scanW = w * 0.32f
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.Transparent,
                        0.5f to Color(0xFF1F2329).copy(alpha = 0.32f),
                        1f to Color.Transparent,
                        startX = scanX - scanW,
                        endX = scanX + scanW,
                    ),
                    topLeft = Offset(scanX - scanW, h - 3.dp.toPx()),
                    size = Size(scanW * 2f, 3.dp.toPx()),
                )
            }
        }

        // ขอบปุ่มสว่างขึ้นเมื่อกด
        Box(
            Modifier
                .matchParentSize()
                .border(
                    width = if (pressed || loading) 1.5.dp else 1.dp,
                    color = if (pressed || loading) Color.White else Color(0xFFF2F2F2),
                    shape = shape,
                )
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text,
                Modifier.align(Alignment.Center),
                color = Color(0xFF121212),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .graphicsLayer { translationX = arrowOffset.toPx() },
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = loading,
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.7f, animationSpec = tween(180))) togetherWith
                            (fadeOut(tween(150)) + scaleOut(targetScale = 0.7f, animationSpec = tween(150)))
                    },
                    label = "primaryBtnIcon",
                ) { isLoading ->
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color(0xFF181818),
                            trackColor = Color(0x33181818),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF202020),
                        )
                    }
                }
            }
        }
    }
}

// ---------- ปุ่มรอง (พื้นเข้ม ขอบเทา + ย่อเด้งเวลาแตะ) ----------
@Composable
private fun SecondaryButton(text: String, icon: ImageVector? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.968f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "secondaryBtnScale",
    )

    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(if (pressed) Color(0xFF242426) else Color(0xFF1B1B1B))
            .border(1.dp, if (pressed) Color(0xFF888C94) else Color(0xFF4E4E4E), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp), tint = Color(0xFFD8D8D8))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = Color(0xFFF0F0F0), fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

// ---------- ป้ายชื่อช่อง ----------
@Composable
private fun FieldLabel(text: String) {
    Text(text, color = Color(0xFFE6E6E6), fontSize = 15.sp, lineHeight = 22.sp)
}

// ---------- ช่องกรอกโค้ด ----------
@Composable
private fun CodeField(
    value: String,
    onValueChange: (String) -> Unit,
    highlight: Boolean = false,
    onDone: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    var focused by remember { mutableStateOf(false) }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(color = TextMain, fontSize = 16.sp),
        cursorBrush = SolidColor(TextMain),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier
            .fillMaxWidth()
            .height(53.dp)
            .onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(FieldBg)
                    .border(1.dp, if (focused || highlight) FieldBorderActive else FieldBorder, shape)
                    .padding(horizontal = 17.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.ConfirmationNumber, null, Modifier.size(20.dp), tint = HintGray)
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text("กรอกข้อมูล Guest ID ของคุณ", color = HintGray, fontSize = 16.sp)
                    }
                    inner()
                }
            }
        },
    )
}

enum class RedeemStatus { Input, Success, Error }

// ---------- หน้าจอ (stateless) ----------
@Composable
fun RedeemScreen(
    status: RedeemStatus,
    code: String,
    loading: Boolean,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBackToInput: () -> Unit,
    onEnterGame: () -> Unit,
    onOpenShop: () -> Unit,
) {
    AriyaScreenFrame {
        AriyaCard {
            AnimatedContent(
                targetState = status,
                transitionSpec = {
                    ((fadeIn(tween(300)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(300)) +
                        slideInVertically(tween(300)) { it / 16 }) togetherWith
                        (fadeOut(tween(180)) +
                            scaleOut(targetScale = 0.98f, animationSpec = tween(180))))
                },
                label = "redeemStatusContent",
            ) { targetStatus ->
                when (targetStatus) {
                    // 1) กรอกโค้ด
                    RedeemStatus.Input -> Column {
                        FieldLabel("Guest ID")
                        Spacer(Modifier.height(8.dp))
                        CodeField(code, onCodeChange, onDone = onSubmit)
                        Spacer(Modifier.height(16.dp))
                        PrimaryButton("ลงโค้ด", enabled = !loading, loading = loading, onClick = onSubmit)
                        Spacer(Modifier.height(10.dp))
                        SecondaryButton("ร้านค้า", Icons.Outlined.ShoppingBag, onOpenShop)
                    }

                    // 2) ลงโค้ดสำเร็จ
                    RedeemStatus.Success -> {
                        val badgeScale = remember { Animatable(0.45f) }
                        val ringPulse = remember { Animatable(0f) }
                        LaunchedEffect(Unit) {
                            launch {
                                badgeScale.animateTo(
                                    1f,
                                    spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
                                )
                            }
                            launch {
                                ringPulse.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
                            }
                        }

                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                                Canvas(Modifier.matchParentSize()) {
                                    val p = ringPulse.value
                                    if (p in 0.01f..0.99f) {
                                        val r = 27.5.dp.toPx() + 14.dp.toPx() * p
                                        drawCircle(
                                            color = Color(0xFFEAF2F8).copy(alpha = (1f - p) * 0.55f),
                                            radius = r,
                                        )
                                    }
                                }
                                Box(
                                    Modifier
                                        .size(55.dp)
                                        .graphicsLayer {
                                            scaleX = badgeScale.value
                                            scaleY = badgeScale.value
                                        }
                                        .clip(CircleShape)
                                        .background(Color(0xFF292929))
                                        .border(1.dp, Color(0xFF7B7F87), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.Check, null, Modifier.size(26.dp), tint = TextMain)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("ลงโค้ดสำเร็จ", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("คุณใช้โค้ดนี้เรียบร้อยแล้ว", color = TextSub, fontSize = 16.sp)
                            Spacer(Modifier.height(24.dp))
                            PrimaryButton("เข้าเกม", onClick = onEnterGame)
                            Spacer(Modifier.height(10.dp))
                            SecondaryButton("ร้านค้า", Icons.Outlined.ShoppingBag, onOpenShop)
                            Spacer(Modifier.height(10.dp))
                            SecondaryButton("กลับหน้าลงโค้ด", onClick = onBackToInput)
                        }
                    }

                    // 3) ลงโค้ดไม่สำเร็จ
                    RedeemStatus.Error -> {
                        val shakeT = remember { Animatable(0f) }
                        LaunchedEffect(Unit) {
                            shakeT.animateTo(1f, tween(450, easing = LinearEasing))
                        }
                        val shakeOffsetDp = if (shakeT.value < 1f) {
                            val t = shakeT.value
                            (sin(t * 5f * PI.toFloat()) * exp(-3.5f * t) * 7f).dp
                        } else {
                            0.dp
                        }

                        Column {
                            Row(
                                modifier = Modifier.offset(x = shakeOffsetDp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Outlined.ErrorOutline, null, Modifier.size(22.dp), tint = Color(0xFFD5D5D5))
                                Spacer(Modifier.width(12.dp))
                                Text("ลงโค้ดไม่สำเร็จ", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(24.dp))
                            FieldLabel("Guest ID")
                            Spacer(Modifier.height(8.dp))
                            CodeField(code, onCodeChange, highlight = true, onDone = onSubmit)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "รูปแบบข้อมูล Guest ID ไม่ถูกต้อง โปรดตรวจสอบแล้วลองอีกครั้ง",
                                color = Color(0xFFBDBDBD),
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.height(20.dp))
                            PrimaryButton("ลองอีกครั้ง", enabled = !loading, loading = loading, onClick = onSubmit)
                            Spacer(Modifier.height(10.dp))
                            SecondaryButton("ร้านค้า", Icons.Outlined.ShoppingBag, onOpenShop)
                        }
                    }
                }
            }
        }
    }
}

// ---------- ตัวคุมสถานะ ----------
@Composable
fun RedeemRoute(
    onRedeem: suspend (code: String) -> Boolean, // เรียก API ของคุณตรงนี้ → true = สำเร็จ
    onEnterGame: () -> Unit,
    onOpenShop: () -> Unit,
) {
    val hostFade = LocalEnterGameFadeController.current
    if (hostFade != null) {
        RedeemRouteContent(
            fadeController = hostFade,
            onRedeem = onRedeem,
            onEnterGame = onEnterGame,
            onOpenShop = onOpenShop,
        )
    } else {
        AriyaBlackFadeHost {
            val localFade = LocalEnterGameFadeController.current!!
            RedeemRouteContent(
                fadeController = localFade,
                onRedeem = onRedeem,
                onEnterGame = onEnterGame,
                onOpenShop = onOpenShop,
            )
        }
    }
}

@Composable
private fun RedeemRouteContent(
    fadeController: EnterGameFadeController,
    onRedeem: suspend (code: String) -> Boolean,
    onEnterGame: () -> Unit,
    onOpenShop: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var code by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(RedeemStatus.Input) }
    var loading by remember { mutableStateOf(false) }

    fun submit() {
        if (loading || fadeController.isFading) return
        if (code.isBlank()) { status = RedeemStatus.Error; return }
        loading = true
        scope.launch {
            val start = System.currentTimeMillis()
            val ok = runCatching { onRedeem(code.trim()) }.getOrDefault(false)
            val elapsed = System.currentTimeMillis() - start
            if (elapsed < 420L) delay(420L - elapsed)
            status = if (ok) RedeemStatus.Success else RedeemStatus.Error
            loading = false
        }
    }

    RedeemScreen(
        status = status,
        code = code,
        loading = loading,
        onCodeChange = { code = it },
        onSubmit = ::submit,
        onBackToInput = { code = ""; status = RedeemStatus.Input },
        onEnterGame = { fadeController.trigger(onEnterGame) },
        onOpenShop = { fadeController.trigger(onOpenShop) },
    )
}

// ---------- Preview ----------
@Preview(widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun PreviewInput() =
    RedeemScreen(RedeemStatus.Input, "", false, {}, {}, {}, {}, {})

@Preview(widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun PreviewSuccess() =
    RedeemScreen(RedeemStatus.Success, "", false, {}, {}, {}, {}, {})

@Preview(widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun PreviewError() =
    RedeemScreen(RedeemStatus.Error, "ARIYA-24X", false, {}, {}, {}, {}, {})

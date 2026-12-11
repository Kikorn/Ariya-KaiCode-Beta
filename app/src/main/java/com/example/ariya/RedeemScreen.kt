package com.example.ariya

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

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
    Box(Modifier.fillMaxSize()) {
        // พื้นหลังไล่เฉดดำ + แสงเรืองด้านซ้าย
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                Brush.verticalGradient(
                    0f to Color(0xFF0E0E0E),
                    0.49f to Color(0xFF111111),
                    1f to Color(0xFF090909),
                )
            )
            val r = size.height * (811.538f / 844f)
            scale(scaleX = 205.263f / 811.538f, scaleY = 1f, pivot = Offset(0f, size.height / 2)) {
                drawRect(
                    brush = Brush.radialGradient(
                        0f to Color(0xFF373737).copy(alpha = 0.68f),
                        0.56f to Color(0xFF1E1E1E).copy(alpha = 0.48f),
                        1f to Color(0xFF0C0C0C).copy(alpha = 0f),
                        center = Offset(0f, size.height / 2),
                        radius = r,
                    ),
                    size = Size(r, size.height),
                )
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            AriyaHeader()
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AriyaHeader() {
    // ศูนย์กลางโลโก้ (ใช้ร่วมกับวงแหวนให้อยู่กึ่งกลางเดียวกัน)
    val logoSize = 176.dp
    val logoTop = 80.dp
    val logoCenterY = logoTop + logoSize / 2

    Box(Modifier.fillMaxWidth().height(346.dp)) {
        // โลโก้วิดีโอ ลอยไปมาเบา ๆ
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = logoTop)
                .size(logoSize)
                .ariyaFloating()
        ) {
            AriyaLogoVideo(Modifier.fillMaxSize())
            // ไล่ขอบวิดีโอให้กลืนกับพื้นหลัง (ไม่เห็นเป็นกรอบสี่เหลี่ยมดำ)
            Canvas(Modifier.fillMaxSize()) {
                drawRect(
                    Brush.radialGradient(
                        0f to Color.Transparent,
                        0.80f to Color.Transparent,
                        1f to Color(0xFF0F0F0F),
                    )
                )
            }
        }
        // วงแหวน 4 วง (วาดทับวิดีโอ เพื่อให้เห็นวงในด้วย)
        Canvas(Modifier.matchParentSize()) {
            val cx = size.width / 2
            val cy = logoCenterY.toPx()
            listOf(158.5f, 134.5f, 110.5f, 86.5f).forEach { r ->
                val rp = r.dp.toPx()
                drawCircle(
                    brush = Brush.verticalGradient(
                        0f to Color(0xFF565656).copy(alpha = 0.38f),
                        0.53f to Color(0xFF515151).copy(alpha = 0.18f),
                        1f to Color(0xFF383838).copy(alpha = 0f),
                        startY = cy - rp - 0.5f.dp.toPx(),
                        endY = cy + rp + 0.5f.dp.toPx(),
                    ),
                    radius = rp,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }
        Text(
            text = "ARIYA SHOP",
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 250.dp),
            color = Color.White,
            fontSize = 34.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 5.sp,
        )
        // เส้นขีดเล็ก ๆ ใต้ชื่อร้าน
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 316.dp)
                .size(32.dp, 1.dp)
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xFF464646),
                        0.5f to Color(0xFFA7A7A7),
                        1f to Color(0xFF464646),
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
            .border(1.dp, CardBorder, shape)
            .padding(20.dp),
        content = content,
    )
}

// ---------- ปุ่มหลัก (สีขาวเงิน + ลูกศรขวา) ----------
@Composable
private fun PrimaryButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFFFDFDFD),
                    0.57f to Color(0xFFEAEAEA),
                    1f to Color(0xFFD5D5D5),
                )
            )
            .border(1.dp, Color(0xFFF2F2F2), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
    ) {
        Text(
            text,
            Modifier.align(Alignment.Center),
            color = Color(0xFF121212),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.align(Alignment.CenterEnd).size(16.dp),
            tint = Color(0xFF202020),
        )
    }
}

// ---------- ปุ่มรอง (พื้นเข้ม ขอบเทา) ----------
@Composable
private fun SecondaryButton(text: String, icon: ImageVector? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(Color(0xFF1B1B1B))
            .border(1.dp, Color(0xFF4E4E4E), shape)
            .clickable(onClick = onClick),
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
            when (status) {
                // 1) กรอกโค้ด
                RedeemStatus.Input -> {
                    FieldLabel("Guest ID")
                    Spacer(Modifier.height(8.dp))
                    CodeField(code, onCodeChange, onDone = onSubmit)
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton("ลงโค้ด", enabled = !loading, onClick = onSubmit)
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton("ร้านค้า", Icons.Outlined.ShoppingBag, onOpenShop)
                }

                // 2) ลงโค้ดสำเร็จ
                RedeemStatus.Success -> Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .size(55.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF292929))
                            .border(1.dp, Color(0xFF6F6F6F), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Check, null, Modifier.size(26.dp), tint = TextMain)
                    }
                    Spacer(Modifier.height(16.dp))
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

                // 3) ลงโค้ดไม่สำเร็จ
                RedeemStatus.Error -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                    PrimaryButton("ลองอีกครั้ง", enabled = !loading, onClick = onSubmit)
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton("ร้านค้า", Icons.Outlined.ShoppingBag, onOpenShop)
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
    var code by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(RedeemStatus.Input) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        if (loading) return
        if (code.isBlank()) { status = RedeemStatus.Error; return }
        loading = true
        scope.launch {
            val ok = runCatching { onRedeem(code.trim()) }.getOrDefault(false)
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
        onEnterGame = onEnterGame,
        onOpenShop = onOpenShop,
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

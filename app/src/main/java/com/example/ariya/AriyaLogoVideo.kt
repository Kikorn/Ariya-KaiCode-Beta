package com.example.ariya

import android.net.Uri
import android.view.TextureView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

// ---------- โลโก้แบบวิดีโอ ----------
// เล่นไฟล์ res/raw/ariya_logo_video.mp4 วนซ้ำ ไม่มีเสียง
// ใช้ TextureView (ไม่ใช่ VideoView/SurfaceView) เพื่อให้ขยับ/ซ้อนทับ/จางเข้าออกกับ Compose ได้ปกติ
// ต้องวางในกรอบสี่เหลี่ยมจัตุรัส (ไฟล์วิดีโอเป็น 1:1) ไม่งั้นภาพจะยืด
@Composable
fun AriyaLogoVideo(
    modifier: Modifier = Modifier,
    fadeInMillis: Int = 500,
    onFirstFrame: () -> Unit = {},
    onError: () -> Unit = {},
) {
    val context = LocalContext.current
    val firstFrameCallback by rememberUpdatedState(onFirstFrame)
    val errorCallback by rememberUpdatedState(onError)
    var shown by remember { mutableStateOf(false) }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            addListener(
                object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        shown = true
                        firstFrameCallback()
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        errorCallback()
                    }
                }
            )
            setMediaItem(
                MediaItem.fromUri(
                    Uri.parse("android.resource://${context.packageName}/${R.raw.ariya_logo_video}")
                )
            )
            repeatMode = Player.REPEAT_MODE_ALL
            volume = 0f
            playWhenReady = true
            prepare()
        }
    }

    // ปล่อยตัวเล่นเมื่อออกจากหน้านี้
    DisposableEffect(player) {
        onDispose { player.release() }
    }

    // พักวิดีโอตอนแอปไปอยู่เบื้องหลัง / เล่นต่อเมื่อกลับมา
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, player) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> player.play()
                Lifecycle.Event.ON_STOP -> player.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // ค่อย ๆ ปรากฏหลังเฟรมแรกขึ้น (กันจอวาบตอนวิดีโอยังไม่พร้อม)
    val fade by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(fadeInMillis),
        label = "logoVideoFade",
    )

    AndroidView(
        factory = { ctx -> TextureView(ctx).also { player.setVideoTextureView(it) } },
        modifier = modifier.graphicsLayer { alpha = fade },
    )
}

// ---------- ลอยไปมาเบา ๆ ----------
// ใช้ได้กับทุก Composable: Modifier.ariyaFloating()
// ขยับขึ้นลง + เอียงซ้ายขวาเล็กน้อย + พองหายใจนิด ๆ โดยแต่ละอย่างมีจังหวะต่างกัน จึงดูเป็นธรรมชาติ ไม่ซ้ำเป็นแพตเทิร์น
// amplitude = ระยะลอยขึ้น/ลงสูงสุด (ยิ่งมากยิ่งลอยแรง)
fun Modifier.ariyaFloating(amplitude: Dp = 8.dp): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "ariyaFloat")
    val bob by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable<Float>(
            animation = tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob",
    )
    val sway by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable<Float>(
            animation = tween(5400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sway",
    )
    val tilt by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable<Float>(
            animation = tween(6800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tilt",
    )
    val breathe by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable<Float>(
            animation = tween(4600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathe",
    )
    val amplitudePx = with(LocalDensity.current) { amplitude.toPx() }

    graphicsLayer {
        translationY = bob * amplitudePx
        translationX = sway * amplitudePx * 0.5f
        rotationZ = tilt * 1.5f
        val s = 1f + breathe * 0.02f
        scaleX = s
        scaleY = s
    }
}

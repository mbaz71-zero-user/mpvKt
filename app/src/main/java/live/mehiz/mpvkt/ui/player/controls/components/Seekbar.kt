package live.mehiz.mpvkt.ui.player.controls.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SeekbarPillAction { NONE, REWIND_10, FAST_2X, FORWARD_10 }

@Composable
fun MinimalYoutubeStylePlayerOverlay(
    isPlaying: Boolean,
    isLocked: Boolean,
    currentPositionSec: Float,
    durationSec: Float,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Float) -> Unit,
    onSkipBy: (Float) -> Unit, // -10f atau +10f
    onSetSpeed: (Float) -> Unit, // 2.0f saat long-press, 1.0f saat dilepas
    onPrevVideo: () -> Unit,
    onNextVideo: () -> Unit,
    onToggleLock: () -> Unit,
    onRotateScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Visibilitas kontrol penuh (saat single tap) vs seekbar saja (saat long-press / -10 / +10)
    var showFullControls by remember { mutableStateOf(false) }
    var showSeekbarOnly by remember { mutableStateOf(false) }
    var activeAction by remember { mutableStateOf(SeekbarPillAction.NONE) }
    var isLongPressing by remember { mutableStateOf(false) }

    // Animasi khusus label di dalam pil merah (zoom-in lalu fade-out)
    val labelScale = remember { Animatable(0.75f) }
    val labelAlpha = remember { Animatable(0f) }
    var sequenceJob by remember { mutableStateOf<Job?>(null) }

    fun triggerStickyPillSequence(action: SeekbarPillAction, keepFullControls: Boolean = false) {
        sequenceJob?.cancel()
        sequenceJob = scope.launch {
            activeAction = action
            if (!keepFullControls) {
                showFullControls = false
                showSeekbarOnly = true
            }

            // Fase 1: Zoom in label di dalam pil seekbar (120ms)
            labelScale.snapTo(0.72f)
            labelAlpha.snapTo(0f)
            launch { labelAlpha.animateTo(1f, tween(90)) }
            labelScale.animateTo(1.08f, tween(120, easing = FastOutSlowInEasing))
            labelScale.animateTo(1.0f, tween(60))

            // Tahan terbaca sejenak (320ms)
            delay(320)

            // Fase 2: Label fade out, pil kembali polos (200ms)
            labelAlpha.animateTo(0f, tween(200))
            activeAction = SeekbarPillAction.NONE

            // Fase 3: Jeda sepersekian detik agar pil terasa sticky di garis seekbar (260ms)
            delay(260)

            // Fase 4: Garis seekbar lurus ikut menghilang bersih (meski long-press masih ditahan)
            if (!keepFullControls) {
                showSeekbarOnly = false
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isLocked, showFullControls) {
                detectTapGestures(
                    onTap = {
                        if (isLocked) return@detectTapGestures
                        showSeekbarOnly = false
                        showFullControls = !showFullControls
                        onTogglePlayPause()
                    },
                    onDoubleTap = { offset ->
                        if (isLocked) return@detectTapGestures
                        val isLeft = offset.x < size.width / 2f
                        if (isLeft) {
                            onSkipBy(-10f)
                            triggerStickyPillSequence(SeekbarPillAction.REWIND_10)
                        } else {
                            onSkipBy(10f)
                            triggerStickyPillSequence(SeekbarPillAction.FORWARD_10)
                        }
                    },
                    onLongPress = {
                        if (isLocked) return@detectTapGestures
                        isLongPressing = true
                        onSetSpeed(2.0f)
                        triggerStickyPillSequence(SeekbarPillAction.FAST_2X)
                    },
                    onPress = {
                        tryAwaitRelease()
                        if (isLongPressing) {
                            isLongPressing = false
                            onSetSpeed(1.0f)
                        }
                    }
                )
            }
    ) {
        // 1. Kontrol Tengah Modern Minimalis (Prev, Play/Pause, Next) saat single-click
        AnimatedVisibility(
            visible = showFullControls && !isLocked,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MinimalCircleButton(onClick = onPrevVideo) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                MinimalCircleButton(sizeDp = 48, onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                MinimalCircleButton(onClick = onNextVideo) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }

        // 2. Baris Atas Seekbar (Kunci & Rotasi dipertahankan, tanpa teks 1.00x)
        AnimatedVisibility(
            visible = showFullControls,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(onClick = onToggleLock, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = "Lock",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (!isLocked) {
                        IconButton(onClick = onRotateScreen, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.ScreenRotation,
                                contentDescription = "Rotate",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Seekbar Mulus + Pil Merah Sticky Inline (-10 | 2X » | +10)
        val isSeekbarVisible = !isLocked && (showFullControls || showSeekbarOnly)
        AnimatedVisibility(
            visible = isSeekbarVisible,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(240)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Waktu minimalis 00:00 / akhir
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${formatTime(currentPositionSec)} / ${formatTime(durationSec)}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Track Seekbar Mulus dengan Pil Merah Tertanam di Dalam Jalur
                var trackWidthPx by remember { mutableFloatStateOf(1f) }
                val progress = if (durationSec > 0f) (currentPositionSec / durationSec).coerceIn(0f, 1f) else 0f
                val pillWidthDp = if (activeAction != SeekbarPillAction.NONE) 46.dp else 22.dp
                val pillWidthPx = with(density) { pillWidthDp.toPx() }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                        .pointerInput(durationSec) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val ratio = (change.position.x / trackWidthPx).coerceIn(0f, 1f)
                                onSeekTo(ratio * durationSec)
                            }
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Garis latar belakang mulus
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                    // Garis progres merah
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFFFF0000))
                    )
                    // Pil Merah Kotak Membulat (Sticky Inline di Garis Seekbar)
                    val offsetX = ((trackWidthPx - pillWidthPx) * progress).roundToInt()
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(offsetX, 0) }
                            .width(pillWidthDp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFFFF0000)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (activeAction != SeekbarPillAction.NONE) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .alpha(labelAlpha.value)
                                    .graphicsLayer {
                                        scaleX = labelScale.value
                                        scaleY = labelScale.value
                                    }
                            ) {
                                when (activeAction) {
                                    SeekbarPillAction.REWIND_10 -> Text("-10", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    SeekbarPillAction.FORWARD_10 -> Text("+10", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    SeekbarPillAction.FAST_2X -> {
                                        Text("2X", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Icon(Icons.Rounded.FastForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                    }
                                    else -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalCircleButton(sizeDp: Int = 38, onClick: () -> Unit, content: @Composable () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.45f))
    ) { content() }
}

private fun formatTime(seconds: Float): String {
    val total = seconds.toInt().coerceAtLeast(0)
    val mins = total / 60
    val secs = total % 60
    return "%02d:%02d".format(mins, secs)
}

package live.mehiz.mpvkt.ui.player.controls.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.vivvvek.seeker.Seeker
import dev.vivvvek.seeker.SeekerDefaults
import dev.vivvvek.seeker.Segment
import `is`.xyz.mpv.Utils
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import live.mehiz.mpvkt.ui.player.controls.LocalPlayerButtonsClickEvent

private val YouTubeRed = Color(0xFFFF0033)

@Composable
fun SeekbarWithTimers(
  position: Float,
  duration: Float,
  readAheadValue: Float,
  onValueChange: (Float) -> Unit,
  onValueChangeFinished: () -> Unit,
  timersInverted: Pair<Boolean, Boolean>,
  positionTimerOnClick: () -> Unit,
  durationTimerOnCLick: () -> Unit,
  chapters: ImmutableList<Segment>,
  modifier: Modifier = Modifier,
  doubleTapSeekAmount: Int = 0,
  is2xActive: Boolean = false,
  onSeekOverlayActiveChange: (Boolean) -> Unit = {},
) {
  val clickEvent = LocalPlayerButtonsClickEvent.current

  // Fase animasi -10/+10:
  // 0 = idle, 1 = kotak/pill merah -10/+10 (zoom-in), 2 = menyusut jadi bulat utuh + jeda sejenak, 3 = fade-out
  var seekPhase by remember { mutableIntStateOf(0) }
  var seekDir by remember { mutableIntStateOf(0) }
  var seekPulse by remember { mutableIntStateOf(0) }

  LaunchedEffect(doubleTapSeekAmount) {
    if (doubleTapSeekAmount != 0) {
      seekDir = doubleTapSeekAmount
      seekPulse += 1
    }
  }

  LaunchedEffect(seekPulse) {
    if (seekPulse > 0) {
      onSeekOverlayActiveChange(true)
      seekPhase = 1
      delay(950)
      // Morfologi menyusut menjadi bulat merah utuh dan jeda sebentar sebelum fade-out
      seekPhase = 2
      delay(600)
      // Fade-out memudar halus
      seekPhase = 3
      delay(400)
      seekPhase = 0
      onSeekOverlayActiveChange(false)
    }
  }

  val isSeekSolo = seekPhase > 0
  val overallAlpha by animateFloatAsState(
    targetValue = if (seekPhase == 3) 0f else 1f,
    animationSpec = tween(durationMillis = 360),
    label = "yt_seek_solo_fade",
  )

  // Koreografi 2x:
  // 1) Durasi melakukan early fade-out lebih dulu (140ms)
  // 2) Baru pill merah 2x pop-up tepat di tengah atas line (delay 130ms)
  var show2xPill by remember { mutableStateOf(false) }
  LaunchedEffect(is2xActive) {
    if (is2xActive) {
      delay(130)
      show2xPill = true
    } else {
      show2xPill = false
    }
  }

  val pillWidth by animateDpAsState(
    targetValue = when (seekPhase) {
      1 -> 58.dp
      2, 3 -> 16.dp
      else -> 0.dp
    },
    animationSpec = tween(durationMillis = 240),
    label = "yt_morph_w",
  )
  val pillHeight by animateDpAsState(
    targetValue = when (seekPhase) {
      1 -> 28.dp
      2, 3 -> 16.dp
      else -> 0.dp
    },
    animationSpec = tween(durationMillis = 240),
    label = "yt_morph_h",
  )

  // Timeline dibuat agak masuk ke tengah (padding horizontal 32.dp)
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 32.dp)
      .alpha(overallAlpha),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Area tepat di atas line seekbar (rapat ke garis)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(32.dp),
    ) {
      // Teks durasi gabung (10:21 / 20:24) tepat di atas line; early fade-out saat 2x aktif & hilang saat -10/+10 solo
      val showDuration = !isSeekSolo && !is2xActive
      val durationAlpha by animateFloatAsState(
        targetValue = if (showDuration) 1f else 0f,
        animationSpec = tween(durationMillis = if (is2xActive) 120 else 220),
        label = "yt_duration_early_fade",
      )
      if (durationAlpha > 0.01f) {
        val posStr = Utils.prettyTime(position.toInt(), timersInverted.first)
        val durStr = Utils.prettyTime(
          (if (timersInverted.second) position - duration else duration).toInt(),
          timersInverted.second,
        )
        val interactionSource = remember { MutableInteractionSource() }
        Text(
          text = "$posStr / $durStr",
          color = Color.White,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          style = MaterialTheme.typography.labelMedium.copy(
            shadow = Shadow(Color.Black.copy(alpha = 0.85f), blurRadius = 6f),
          ),
          modifier = Modifier
            .align(Alignment.BottomStart)
            .alpha(durationAlpha)
            .clickable(
              interactionSource = interactionSource,
              indication = ripple(),
              onClick = {
                clickEvent()
                durationTimerOnCLick()
              },
            )
            .padding(bottom = 2.dp),
        )
      }

      // Pill merah 2x dikunci mutlak tepat di tengah atas line (tidak pernah loncat ke kanan)
      AnimatedVisibility(
        visible = !isSeekSolo && show2xPill,
        enter = fadeIn(tween(180)) + scaleIn(tween(200), initialScale = 0.78f),
        exit = fadeOut(tween(350)) + scaleOut(tween(250), targetScale = 0.85f),
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 2.dp),
      ) {
        Box(
          modifier = Modifier
            .height(24.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(YouTubeRed)
            .padding(horizontal = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "2x",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
          )
        }
      }

      // Kotak/pill merah -10 / +10 yang menyusut ke bulat utuh + jeda sebelum fade-out
      if (isSeekSolo) {
        val alignSide = if (seekDir < 0) Alignment.BottomStart else Alignment.BottomEnd
        Box(
          modifier = Modifier
            .align(alignSide)
            .padding(bottom = 2.dp)
            .width(pillWidth)
            .height(pillHeight)
            .clip(RoundedCornerShape(999.dp))
            .background(YouTubeRed),
          contentAlignment = Alignment.Center,
        ) {
          if (seekPhase == 1) {
            Text(
              text = if (seekDir < 0) "-10" else "+10",
              color = Color.White,
              fontSize = 14.sp,
              fontWeight = FontWeight.ExtraBold,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }

    // Garis Seekbar Merah YouTube (rapat di bawah teks durasi / pill merah)
    Seeker(
      value = position.coerceIn(0f, duration),
      range = 0f..duration,
      onValueChange = onValueChange,
      onValueChangeFinished = onValueChangeFinished,
      readAheadValue = readAheadValue,
      segments = chapters
        .filter { it.start in 0f..duration }
        .let { (if (it.isNotEmpty() && it[0].start != 0f) persistentListOf(Segment("", 0f)) + it else it) + it },
      modifier = Modifier
        .fillMaxWidth()
        .height(28.dp),
      colors = SeekerDefaults.seekerColors(
        progressColor = YouTubeRed,
        thumbColor = YouTubeRed,
        trackColor = Color.White.copy(alpha = 0.28f),
        readAheadColor = Color.White.copy(alpha = 0.55f),
      ),
    )
  }
}

@Preview
@Composable
private fun PreviewSeekBar() {
  SeekbarWithTimers(
    5f,
    20f,
    4f,
    {},
    {},
    Pair(false, true),
    {},
    {},
    persistentListOf<Segment>(),
  )
}

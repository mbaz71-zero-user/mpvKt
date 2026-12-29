package live.mehiz.mpvkt.ui.player.controls.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import live.mehiz.mpvkt.ui.player.controls.LocalPlayerButtonsClickEvent
import live.mehiz.mpvkt.ui.theme.spacing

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
  paused: Boolean = false,
  onPlayPauseClick: () -> Unit = {},
  onSeekBackward10: () -> Unit = {},
  onSeekForward10: () -> Unit = {},
  playbackSpeed: Float = 1f,
  onToggle2xSpeed: () -> Unit = {},
) {
  val clickEvent = LocalPlayerButtonsClickEvent.current
  val is2x = playbackSpeed >= 1.95f
  Row(
    modifier = modifier.height(44.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    // Tombol Play/Pause mini menyatu di kiri seekbar
    Box(
      modifier = Modifier
        .size(34.dp)
        .clip(CircleShape)
        .clickable {
          clickEvent()
          onPlayPauseClick()
        },
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(22.dp),
      )
    }

    // Mundur -10 detik di dalam baris seekbar
    Box(
      modifier = Modifier
        .size(32.dp)
        .clip(CircleShape)
        .clickable {
          clickEvent()
          onSeekBackward10()
        },
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.Replay10,
        contentDescription = "-10s",
        tint = Color.White,
        modifier = Modifier.size(20.dp),
      )
    }

    VideoTimer(
      value = position,
      timersInverted.first,
      onClick = {
        clickEvent()
        positionTimerOnClick()
      },
      modifier = Modifier.widthIn(min = 46.dp),
    )

    Seeker(
      value = position.coerceIn(0f, duration),
      range = 0f..duration,
      onValueChange = onValueChange,
      onValueChangeFinished = onValueChangeFinished,
      readAheadValue = readAheadValue,
      segments = chapters
        .filter { it.start in 0f..duration }
        .let { (if (it.isNotEmpty() && it[0].start != 0f) persistentListOf(Segment("", 0f)) + it else it) + it },
      modifier = Modifier.weight(1f),
      colors = SeekerDefaults.seekerColors(
        progressColor = YouTubeRed,
        thumbColor = YouTubeRed,
        trackColor = Color.White.copy(alpha = 0.28f),
        readAheadColor = Color.White.copy(alpha = 0.55f),
      ),
    )

    VideoTimer(
      value = if (timersInverted.second) position - duration else duration,
      isInverted = timersInverted.second,
      onClick = {
        clickEvent()
        durationTimerOnCLick()
      },
      modifier = Modifier.widthIn(min = 46.dp),
    )

    // Maju +10 detik di dalam baris seekbar
    Box(
      modifier = Modifier
        .size(32.dp)
        .clip(CircleShape)
        .clickable {
          clickEvent()
          onSeekForward10()
        },
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.Forward10,
        contentDescription = "+10s",
        tint = Color.White,
        modifier = Modifier.size(20.dp),
      )
    }

    // Pill 1x / 2x di ujung kanan baris seekbar
    Box(
      modifier = Modifier
        .height(26.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(if (is2x) YouTubeRed else Color.White.copy(alpha = 0.18f))
        .clickable {
          clickEvent()
          onToggle2xSpeed()
        }
        .padding(horizontal = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = if (is2x) "2x" else "${playbackSpeed.toString().removeSuffix(".0")}x",
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun VideoTimer(value: Float, isInverted: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
  val interactionSource = remember { MutableInteractionSource() }
  Text(
    modifier = modifier
      .fillMaxHeight()
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(),
        onClick = onClick,
      )
      .wrapContentHeight(Alignment.CenterVertically),
    text = Utils.prettyTime(value.toInt(), isInverted),
    color = Color.White,
    fontSize = 12.sp,
    textAlign = TextAlign.Center,
  )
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

package live.mehiz.mpvkt.ui.player.controls.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import live.mehiz.mpvkt.ui.theme.spacing
import kotlin.math.roundToInt

private val YouTubeRed = Color(0xFFFF0033)
private val YouTubeRedBoost = Color(0xFFFF5C7C)

fun percentage(value: Float, range: ClosedFloatingPointRange<Float>): Float =
  ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)

fun percentage(value: Int, range: ClosedRange<Int>): Float =
  ((value - range.start - 0f) / (range.endInclusive - range.start)).coerceIn(0f, 1f)

@Composable
fun VerticalSlider(
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  modifier: Modifier = Modifier,
  overflowValue: Float? = null,
  overflowRange: ClosedFloatingPointRange<Float>? = null,
) {
  require(range.contains(value)) { "Value must be within the provided range" }
  Box(
    modifier = modifier
      .height(100.dp)
      .width(26.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(Color.Black.copy(alpha = 0.55f)),
    contentAlignment = Alignment.BottomCenter,
  ) {
    val targetHeight by animateFloatAsState(percentage(value, range), label = "vsliderheight")
    Box(
      Modifier
        .fillMaxWidth()
        .fillMaxHeight(targetHeight)
        .background(YouTubeRed),
    )
    if (overflowRange != null && overflowValue != null) {
      val overflowHeight by animateFloatAsState(
        percentage(overflowValue, overflowRange),
        label = "vslideroverflowheight",
      )
      Box(
        Modifier
          .fillMaxWidth()
          .fillMaxHeight(overflowHeight)
          .background(YouTubeRedBoost),
      )
    }
  }
}

@Composable
fun VerticalSlider(
  value: Int,
  range: ClosedRange<Int>,
  modifier: Modifier = Modifier,
  overflowValue: Int? = null,
  overflowRange: ClosedRange<Int>? = null,
) {
  require(range.contains(value)) { "Value must be within the provided range" }
  Box(
    modifier = modifier
      .height(100.dp)
      .width(26.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(Color.Black.copy(alpha = 0.55f)),
    contentAlignment = Alignment.BottomCenter,
  ) {
    val targetHeight by animateFloatAsState(percentage(value, range), label = "vsliderheight")
    Box(
      Modifier
        .fillMaxWidth()
        .fillMaxHeight(targetHeight)
        .background(YouTubeRed),
    )
    if (overflowRange != null && overflowValue != null) {
      val overflowHeight by animateFloatAsState(
        percentage(overflowValue, overflowRange),
        label = "vslideroverflowheight",
      )
      Box(
        Modifier
          .fillMaxWidth()
          .fillMaxHeight(overflowHeight)
          .background(YouTubeRedBoost),
      )
    }
  }
}

@Composable
fun BrightnessSlider(brightness: Float, range: ClosedFloatingPointRange<Float>, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),
  ) {
    Text(
      (brightness * 100).roundToInt().coerceIn(0, 100).toString(),
      color = Color.White,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.bodySmall.copy(
        shadow = Shadow(Color.Black.copy(alpha = 0.85f), blurRadius = 6f),
      ),
    )
    VerticalSlider(
      brightness,
      range,
    )
    Icon(
      when (percentage(brightness, range)) {
        in 0f..0.3f -> Icons.Default.BrightnessLow
        in 0.3f..0.6f -> Icons.Default.BrightnessMedium
        in 0.6f..1f -> Icons.Default.BrightnessHigh
        else -> Icons.Default.BrightnessMedium
      },
      null,
      tint = Color.White,
    )
  }
}

@Composable
fun VolumeSlider(
  volume: Int,
  mpvVolume: Int,
  range: ClosedRange<Int>,
  boostRange: ClosedRange<Int>?,
  modifier: Modifier = Modifier,
  displayAsPercentage: Boolean = false,
) {
  val percentage = (percentage(volume, range) * 100).roundToInt()
  val boostVolume = mpvVolume - 100
  val totalVolumeStep10 = (((percentage + boostVolume).coerceAtLeast(0)) / 10.0).roundToInt() * 10
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),
  ) {
    Text(
      totalVolumeStep10.toString(),
      color = Color.White,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.bodySmall.copy(
        shadow = Shadow(Color.Black.copy(alpha = 0.85f), blurRadius = 6f),
      ),
    )
    VerticalSlider(
      if (displayAsPercentage) percentage else volume,
      if (displayAsPercentage) 0..100 else range,
      overflowValue = boostVolume,
      overflowRange = boostRange,
    )
    Icon(
      when (percentage) {
        0 -> Icons.AutoMirrored.Default.VolumeOff
        in 1..30 -> Icons.AutoMirrored.Default.VolumeMute
        in 31..60 -> Icons.AutoMirrored.Default.VolumeDown
        else -> Icons.AutoMirrored.Default.VolumeUp
      },
      null,
      tint = Color.White,
    )
  }
}

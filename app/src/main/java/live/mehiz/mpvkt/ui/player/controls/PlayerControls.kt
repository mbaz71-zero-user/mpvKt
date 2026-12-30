package live.mehiz.mpvkt.ui.player.controls

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import dev.vivvvek.seeker.Segment
import `is`.xyz.mpv.Utils
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import live.mehiz.mpvkt.App
import live.mehiz.mpvkt.R
import live.mehiz.mpvkt.preferences.preference.collectAsState
import live.mehiz.mpvkt.preferences.preference.minusAssign
import live.mehiz.mpvkt.preferences.preference.plusAssign
import live.mehiz.mpvkt.ui.custombuttons.getButtons
import live.mehiz.mpvkt.ui.player.Decoder
import live.mehiz.mpvkt.ui.player.Panels
import live.mehiz.mpvkt.ui.player.PlayerActivity
import live.mehiz.mpvkt.ui.player.PlayerViewModel
import live.mehiz.mpvkt.ui.player.Sheets
import live.mehiz.mpvkt.ui.player.VideoAspect
import live.mehiz.mpvkt.ui.player.controls.components.BrightnessSlider
import live.mehiz.mpvkt.ui.player.controls.components.ControlsButton
import live.mehiz.mpvkt.ui.player.controls.components.ThumbnailPreview
import live.mehiz.mpvkt.ui.player.controls.components.VolumeSlider
import live.mehiz.mpvkt.ui.player.controls.components.panels.SubColorType
import live.mehiz.mpvkt.ui.player.controls.components.sheets.toFixed
import live.mehiz.mpvkt.ui.theme.playerRippleConfiguration
import live.mehiz.mpvkt.ui.theme.spacing
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Suppress("CompositionLocalAllowlist")
val LocalPlayerButtonsClickEvent = staticCompositionLocalOf { {} }

private enum class StickyPillAction { NONE, REWIND_10, FAST_2X, FORWARD_10 }

@Composable
@Suppress("CyclomaticComplexMethod", "ViewModelForwarding")
fun PlayerControls(viewModel: PlayerViewModel, onBackPress: () -> Unit, modifier: Modifier = Modifier) {
  val spacing = MaterialTheme.spacing
  val playerPreferences = App.graph.playerPreferences
  val audioPreferences = App.graph.audioPreferences
  val playerManager = viewModel.playerManager
  val playback = playerManager.playback
  val interactionSource = remember { MutableInteractionSource() }
  val controlsShown by viewModel.controlsShown.collectAsState()
  val areControlsLocked by viewModel.areControlsLocked.collectAsState()
  val seekBarShown by viewModel.seekBarShown.collectAsState()
  val pausedForCache by playback.pausedForCache.collectAsState()
  val paused by playback.paused.collectAsState()
  val duration by playback.duration.collectAsState()
  val position by playback.position.collectAsState()
  val playbackSpeed by playback.speed.collectAsState()
  val gestureSeekAmount by viewModel.gestureSeekAmount.collectAsState()
  val doubleTapSeekAmount by viewModel.doubleTapSeekAmount.collectAsState()
  var seekbarDragPosition by remember { mutableStateOf<Float?>(null) }
  val gestureSeekPosition = gestureSeekAmount?.let { (it.first + it.second).toFloat() }
  val seekPreviewPosition = seekbarDragPosition ?: gestureSeekPosition
  val thumbnailer = playerManager.thumbnailer
  val thumbnailAspect by thumbnailer.aspect.collectAsState()
  LaunchedEffect(seekPreviewPosition) { thumbnailer.request(seekPreviewPosition?.roundToInt()) }
  var resetControls by remember { mutableStateOf(true) }
  val currentChapter by playback.chapter.collectAsState()
  val decoder by playerManager.video.decoder.collectAsState()
  val playerTimeToDisappear by playerPreferences.playerTimeToDisappear.collectAsState()
  val chapters by playback.chapters.collectAsState()
  val aspectRatio by playerPreferences.videoAspect.collectAsState()
  val multipleSpeedGesture by playerPreferences.holdForMultipleSpeed.collectAsState()

  val scope = rememberCoroutineScope()
  var stickyPillSeekbarVisible by remember { mutableStateOf(false) }
  var activePillAction by remember { mutableStateOf(StickyPillAction.NONE) }
  val pillLabelScale = remember { Animatable(0.72f) }
  val pillLabelAlpha = remember { Animatable(0f) }
  var pillSequenceJob by remember { mutableStateOf<Job?>(null) }

  fun triggerStickyPillSequence(action: StickyPillAction) {
    pillSequenceJob?.cancel()
    pillSequenceJob = scope.launch {
      activePillAction = action
      stickyPillSeekbarVisible = true

      pillLabelScale.snapTo(0.72f)
      pillLabelAlpha.snapTo(0f)
      launch { pillLabelAlpha.animateTo(1f, tween(90)) }
      pillLabelScale.animateTo(1.08f, tween(120, easing = FastOutSlowInEasing))
      pillLabelScale.animateTo(1.0f, tween(60))

      delay(320)

      pillLabelAlpha.animateTo(0f, tween(200))
      activePillAction = StickyPillAction.NONE

      delay(260)

      stickyPillSeekbarVisible = false
      viewModel.hideSeekBar()
    }
  }

  LaunchedEffect(doubleTapSeekAmount) {
    if (doubleTapSeekAmount != 0 && !areControlsLocked) {
      triggerStickyPillSequence(
        if (doubleTapSeekAmount < 0) StickyPillAction.REWIND_10 else StickyPillAction.FORWARD_10,
      )
    }
  }

  val isFastForwarding = multipleSpeedGesture > 0f && playbackSpeed >= (multipleSpeedGesture - 0.05f)
  LaunchedEffect(isFastForwarding) {
    if (isFastForwarding && !areControlsLocked) {
      triggerStickyPillSequence(StickyPillAction.FAST_2X)
    }
  }
    val onOpenSheet: (Sheets) -> Unit = {
    viewModel.sheetShown.update { _ -> it }
    if (it == Sheets.None) {
      viewModel.showControls()
    } else {
      viewModel.hideControls()
      viewModel.panelShown.update { Panels.None }
    }
  }
  val onOpenPanel: (Panels) -> Unit = {
    viewModel.panelShown.update { _ -> it }
    if (it == Panels.None) {
      viewModel.showControls()
    } else {
      viewModel.hideControls()
      viewModel.sheetShown.update { Sheets.None }
    }
  }
  val customButton by viewModel.primaryButton.collectAsState()

  LaunchedEffect(
    controlsShown,
    paused,
    seekbarDragPosition,
    resetControls,
  ) {
    if (controlsShown && !paused && seekbarDragPosition == null) {
      delay(playerTimeToDisappear.toLong().milliseconds)
      viewModel.hideControls()
    }
  }
  val transparentOverlay by animateFloatAsState(
    if (controlsShown && !areControlsLocked) .8f else 0f,
    animationSpec = playerControlsExitAnimationSpec(),
    label = "controls_transparent_overlay",
  )

  GestureHandler(
    viewModel = viewModel,
    interactionSource = interactionSource,
  )

  CompositionLocalProvider(
    LocalRippleConfiguration provides playerRippleConfiguration,
    LocalPlayerButtonsClickEvent provides { resetControls = !resetControls },
    LocalContentColor provides Color.White,
  ) {
    CompositionLocalProvider(
      LocalLayoutDirection provides LayoutDirection.Ltr,
    ) {
      ConstraintLayout(
        modifier = modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              Pair(0f, Color.Black),
              Pair(.2f, Color.Transparent),
              Pair(.7f, Color.Transparent),
              Pair(1f, Color.Black),
            ),
            alpha = transparentOverlay,
          )
          .padding(horizontal = MaterialTheme.spacing.medium),
      ) {
        val (topLeftControls, topRightControls) = createRefs()
        val (volumeSlider, brightnessSlider) = createRefs()
        val unlockControlsButton = createRef()
        val (bottomRightControls, bottomLeftControls) = createRefs()
        val playerPauseButton = createRef()
        val seekbar = createRef()
        val thumbnailPreview = createRef()

        val isBrightnessSliderShown by viewModel.isBrightnessSliderShown.collectAsState()
        val isVolumeSliderShown by viewModel.isVolumeSliderShown.collectAsState()
        val brightness by viewModel.currentBrightness.collectAsState()
        val volume by viewModel.currentVolume.collectAsState()
        val mpvVolume by playerManager.audio.mpvVolume.collectAsState()
        val swapVolumeAndBrightness by playerPreferences.swapVolumeAndBrightness.collectAsState()
        val reduceMotion by playerPreferences.reduceMotion.collectAsState()
        val volumeBoostingCap = audioPreferences.volumeBoostCap.get()

        LaunchedEffect(volume, mpvVolume, isVolumeSliderShown) {
          delay(2000)
          if (isVolumeSliderShown) viewModel.isVolumeSliderShown.update { false }
        }
        LaunchedEffect(brightness, isBrightnessSliderShown) {
          delay(2000)
          if (isBrightnessSliderShown) viewModel.isBrightnessSliderShown.update { false }
        }
        AnimatedVisibility(
          isBrightnessSliderShown,
          enter =
          if (!reduceMotion) {
            slideInHorizontally(playerControlsEnterAnimationSpec()) {
              if (swapVolumeAndBrightness) -it else it
            } + fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit =
          if (!reduceMotion) {
            slideOutHorizontally(playerControlsExitAnimationSpec()) {
              if (swapVolumeAndBrightness) -it else it
            } + fadeOut(playerControlsExitAnimationSpec())
          } else {
            fadeOut(playerControlsExitAnimationSpec())
          },
          modifier = Modifier.constrainAs(brightnessSlider) {
            if (swapVolumeAndBrightness) {
              start.linkTo(parent.start, spacing.medium)
            } else {
              end.linkTo(parent.end, spacing.medium)
            }
            top.linkTo(parent.top)
            bottom.linkTo(parent.bottom)
          },
        ) { BrightnessSlider(brightness, 0f..1f) }

        AnimatedVisibility(
          isVolumeSliderShown,
          enter =
          if (!reduceMotion) {
            slideInHorizontally(playerControlsEnterAnimationSpec()) {
              if (swapVolumeAndBrightness) it else -it
            } + fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit =
          if (!reduceMotion) {
            slideOutHorizontally(playerControlsExitAnimationSpec()) {
              if (swapVolumeAndBrightness) it else -it
            } + fadeOut(playerControlsExitAnimationSpec())
          } else {
            fadeOut(playerControlsExitAnimationSpec())
          },
          modifier = Modifier.constrainAs(volumeSlider) {
            if (swapVolumeAndBrightness) {
              end.linkTo(parent.end, spacing.medium)
            } else {
              start.linkTo(parent.start, spacing.medium)
            }
            top.linkTo(parent.top)
            bottom.linkTo(parent.bottom)
          },
        ) {
          VolumeSlider(
            volume = volume,
            mpvVolume = mpvVolume,
            range = 0..viewModel.maxVolume,
            boostRange = if (volumeBoostingCap > 0) 100..(100 + volumeBoostingCap) else null,
          )
        }

        AnimatedVisibility(
          controlsShown && areControlsLocked,
          enter = fadeIn(),
          exit = fadeOut(),
          modifier = Modifier.constrainAs(unlockControlsButton) {
            top.linkTo(parent.top, spacing.medium)
            start.linkTo(parent.start, spacing.medium)
          },
        ) {
          ControlsButton(
            Icons.Filled.Lock,
            onClick = { viewModel.unlockControls() },
          )
        }

        // Kontrol Tengah: Prev, Play/Pause, Next Modern Minimalis
        AnimatedVisibility(
          visible = (controlsShown && !areControlsLocked) || gestureSeekAmount != null || pausedForCache,
          enter = fadeIn(playerControlsEnterAnimationSpec()),
          exit = fadeOut(playerControlsExitAnimationSpec()),
          modifier = Modifier.constrainAs(playerPauseButton) {
            end.linkTo(parent.absoluteRight)
            start.linkTo(parent.absoluteLeft)
            top.linkTo(parent.top)
            bottom.linkTo(parent.bottom)
          },
        ) {
          val showLoadingCircle by playerPreferences.showLoadingCircle.collectAsState()
          when {
            gestureSeekAmount != null -> {
              Text(
                stringResource(
                  R.string.player_gesture_seek_indicator,
                  if (gestureSeekAmount!!.second >= 0) '+' else '-',
                  Utils.prettyTime(abs(gestureSeekAmount!!.second)),
                  Utils.prettyTime(gestureSeekAmount!!.first + gestureSeekAmount!!.second),
                ),
                style = MaterialTheme.typography.headlineMedium.copy(
                  shadow = Shadow(Color.Black, blurRadius = 5f),
                ),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              )
            }

            pausedForCache && showLoadingCircle -> {
              CircularProgressIndicator(
                Modifier.size(64.dp),
                strokeWidth = 4.dp,
              )
            }

            controlsShown && !areControlsLocked -> {
              Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                MinimalCenterButton(
                  sizeDp = 38,
                  onClick = {
                    resetControls = !resetControls
                    if (chapters.isNotEmpty() && currentChapter > 0) {
                      playback.seekToChapter(currentChapter - 1)
                    } else {
                      viewModel.seekTo(0, precise = false)
                    }
                  },
                ) {
                  Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                  )
                }
                MinimalCenterButton(
                  sizeDp = 48,
                  onClick = {
                    resetControls = !resetControls
                    viewModel.pauseUnpause()
                  },
                ) {
                  Icon(
                    imageVector = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                  )
                }
                MinimalCenterButton(
                  sizeDp = 38,
                  onClick = {
                    resetControls = !resetControls
                    if (chapters.isNotEmpty() && currentChapter < chapters.lastIndex) {
                      playback.seekToChapter(currentChapter + 1)
                    } else {
                      viewModel.seekTo(duration, precise = false)
                    }
                  },
                ) {
                  Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            }
          }
        }

        // Seekbar Mulus + Pil Merah Sticky Inline (-10 | 2X » | +10)
        val isSeekbarVisible = !areControlsLocked && (controlsShown || seekBarShown || stickyPillSeekbarVisible)
        AnimatedVisibility(
          visible = isSeekbarVisible,
          enter = fadeIn(tween(120)),
          exit = fadeOut(tween(240)),
          modifier = Modifier.constrainAs(seekbar) {
            bottom.linkTo(parent.bottom, spacing.medium)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
        ) {
          val preciseSeeking by playerPreferences.preciseSeeking.collectAsState()
          StickyInlineRedSeekbar(
            position = seekPreviewPosition ?: position.toFloat(),
            duration = duration.toFloat(),
            activeAction = activePillAction,
            labelScale = pillLabelScale.value,
            labelAlpha = pillLabelAlpha.value,
            onValueChange = { seekbarDragPosition = it },
            onValueChangeFinished = {
              seekbarDragPosition?.let { viewModel.seekTo(it.roundToInt(), preciseSeeking) }
              seekbarDragPosition = null
            },
          )
        }
                ThumbnailPreview(
          thumbnailer = thumbnailer,
          visible = seekPreviewPosition != null,
          aspect = thumbnailAspect,
          position = seekPreviewPosition ?: position.toFloat(),
          duration = duration.toFloat(),
          modifier = Modifier.zIndex(1f).constrainAs(thumbnailPreview) {
            bottom.linkTo(seekbar.top, spacing.small)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
        )
        val mediaTitle by playback.mediaTitle.collectAsState()
        AnimatedVisibility(
          controlsShown && !areControlsLocked,
          enter = if (!reduceMotion) {
            slideInHorizontally(playerControlsEnterAnimationSpec()) { -it } +
              fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit = if (!reduceMotion) {
            slideOutHorizontally(playerControlsExitAnimationSpec()) { -it } +
              fadeOut(playerControlsExitAnimationSpec())
          } else {
            fadeOut(playerControlsExitAnimationSpec())
          },
          modifier = Modifier.constrainAs(topLeftControls) {
            top.linkTo(parent.top, spacing.medium)
            start.linkTo(parent.start)
            width = Dimension.fillToConstraints
            end.linkTo(topRightControls.start)
          },
        ) {
          TopLeftPlayerControls(
            mediaTitle = mediaTitle,
            onBackClick = onBackPress,
          )
        }
        // Top right controls
        AnimatedVisibility(
          controlsShown && !areControlsLocked,
          enter = if (!reduceMotion) {
            slideInHorizontally(playerControlsEnterAnimationSpec()) { it } +
              fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit = if (!reduceMotion) {
            slideOutHorizontally(playerControlsExitAnimationSpec()) { it } +
              fadeOut(playerControlsExitAnimationSpec())
          } else {
            fadeOut(playerControlsExitAnimationSpec())
          },
          modifier = Modifier.constrainAs(topRightControls) {
            top.linkTo(parent.top, spacing.medium)
            end.linkTo(parent.end)
          },
        ) {
          val showChaptersButton by playerPreferences.showChaptersButton.collectAsState()
          TopRightPlayerControls(
            decoder = decoder,
            onDecoderClick = playerManager.video::cycleDecoder,
            onDecoderLongClick = { onOpenSheet(Sheets.Decoders) },
            isChaptersVisible = showChaptersButton && chapters.isNotEmpty(),
            onChaptersClick = { onOpenSheet(Sheets.Chapters) },
            onSubtitlesClick = { onOpenSheet(Sheets.SubtitleTracks) },
            onSubtitlesLongClick = { onOpenPanel(Panels.SubtitleSettings) },
            onAudioClick = { onOpenSheet(Sheets.AudioTracks) },
            onAudioLongClick = { onOpenPanel(Panels.AudioDelay) },
            onMoreClick = { onOpenSheet(Sheets.More) },
            onMoreLongClick = { onOpenPanel(Panels.VideoFilters) },
          )
        }
        // Bottom right controls
        val customButtonTitle by viewModel.primaryButtonTitle.collectAsState()
        AnimatedVisibility(
          controlsShown && !areControlsLocked,
          enter = if (!reduceMotion) {
            slideInHorizontally(playerControlsEnterAnimationSpec()) { it } +
              fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit = if (!reduceMotion) {
            slideOutHorizontally(playerControlsExitAnimationSpec()) { it } +
              fadeOut(playerControlsExitAnimationSpec())
          } else {
            fadeOut(playerControlsExitAnimationSpec())
          },
          modifier = Modifier.constrainAs(bottomRightControls) {
            bottom.linkTo(seekbar.top)
            end.linkTo(seekbar.end)
          },
        ) {
          val activity = LocalActivity.current!! as PlayerActivity
          BottomRightPlayerControls(
            customButton = customButton,
            customButtonTitle = customButtonTitle,
            isPipAvailable = activity.isPipSupported,
            onPipClick = {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activity.enterPictureInPictureMode(activity.createPipParams())
              } else {
                activity.enterPictureInPictureMode()
              }
            },
            onCustomButtonClick = { customButton?.let(playerManager::runCustomButton) },
            onCustomButtonLongClick = { customButton?.let { playerManager.runCustomButton(it, longPress = true) } },
            onAspectClick = {
              viewModel.changeVideoAspect(
                when (aspectRatio) {
                  VideoAspect.Fit -> VideoAspect.Stretch
                  VideoAspect.Stretch -> VideoAspect.Crop
                  VideoAspect.Crop -> VideoAspect.Fit
                },
              )
            },
          )
        }
        // Bottom left controls: Pertahankan Kunci & Rotasi saja tanpa chip tulisan 1,00x
        AnimatedVisibility(
          controlsShown && !areControlsLocked,
          enter = if (!reduceMotion) {
            slideInHorizontally(playerControlsEnterAnimationSpec()) { -it } +
              fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit = if (!reduceMotion) {
            slideOutHorizontally(playerControlsExitAnimationSpec()) { -it } +
              fadeOut(playerControlsExitAnimationSpec())
          } else {
            fadeOut(playerControlsExitAnimationSpec())
          },
          modifier = Modifier.constrainAs(bottomLeftControls) {
            bottom.linkTo(seekbar.top)
            start.linkTo(seekbar.start)
            width = Dimension.fillToConstraints
            end.linkTo(bottomRightControls.start)
          },
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ControlsButton(
              icon = Icons.Rounded.LockOpen,
              onClick = viewModel::lockControls,
            )
            ControlsButton(
              icon = Icons.Rounded.ScreenRotation,
              onClick = viewModel::cycleScreenRotations,
            )
          }
        }
      }
    }
    PlayerSheetsHost(viewModel, chapters, currentChapter, decoder, playbackSpeed, onOpenSheet, onOpenPanel)
    PlayerPanelsHost(viewModel, onOpenPanel)
  }
}

@Composable
private fun MinimalCenterButton(
  sizeDp: Int,
  onClick: () -> Unit,
  content: @Composable () -> Unit,
) {
  IconButton(
    onClick = onClick,
    modifier = Modifier
      .size(sizeDp.dp)
      .clip(RoundedCornerShape(50))
      .background(Color.Black.copy(alpha = 0.42f)),
  ) {
    content()
  }
}

@Composable
private fun StickyInlineRedSeekbar(
  position: Float,
  duration: Float,
  activeAction: StickyPillAction,
  labelScale: Float,
  labelAlpha: Float,
  onValueChange: (Float) -> Unit,
  onValueChangeFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val safeDuration = duration.coerceAtLeast(0f)
  val safePosition = position.coerceIn(0f, safeDuration)
  val progress = if (safeDuration > 0f) (safePosition / safeDuration).coerceIn(0f, 1f) else 0f

  Column(modifier = modifier.fillMaxWidth()) {
    Text(
      text = "${Utils.prettyTime(safePosition.roundToInt())} / ${Utils.prettyTime(safeDuration.roundToInt())}",
      color = Color.White.copy(alpha = 0.92f),
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.padding(bottom = 4.dp),
    )

    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    val pillWidthDp = if (activeAction != StickyPillAction.NONE) 46.dp else 22.dp
    val pillWidthPx = with(density) { pillWidthDp.toPx() }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(24.dp)
        .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
        .pointerInput(safeDuration) {
          detectHorizontalDragGestures(
            onDragEnd = { onValueChangeFinished() },
            onDragCancel = { onValueChangeFinished() },
          ) { change, _ ->
            change.consume()
            val ratio = (change.position.x / trackWidthPx).coerceIn(0f, 1f)
            onValueChange(ratio * safeDuration)
          }
        },
      contentAlignment = Alignment.CenterStart,
    ) {
      // Garis latar seekbar mulus
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(3.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(Color.White.copy(alpha = 0.28f)),
      )
      // Garis progres merah
      Box(
        modifier = Modifier
          .fillMaxWidth(progress)
          .height(3.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(Color(0xFFFF0000)),
      )
      // Pil merah kotak bersudut membulat yang tertanam sticky di jalur seekbar
      val offsetX = ((trackWidthPx - pillWidthPx) * progress).roundToInt()
      Box(
        modifier = Modifier
          .offset { IntOffset(offsetX, 0) }
          .width(pillWidthDp)
          .height(18.dp)
          .clip(RoundedCornerShape(5.dp))
          .background(Color(0xFFFF0000)),
        contentAlignment = Alignment.Center,
      ) {
        if (activeAction != StickyPillAction.NONE) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .alpha(labelAlpha)
              .graphicsLayer {
                scaleX = labelScale
                scaleY = labelScale
              },
          ) {
            when (activeAction) {
              StickyPillAction.REWIND_10 -> Text(
                text = "-10",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
              )
              StickyPillAction.FORWARD_10 -> Text(
                text = "+10",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
              )
              StickyPillAction.FAST_2X -> {
                Text(
                  text = "2X",
                  color = Color.White,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                )
                Icon(
                  imageVector = Icons.Rounded.FastForward,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(11.dp),
                )
              }
              else -> Unit
            }
          }
        }
      }
    }
  }
}

@Composable
@Suppress("ViewModelForwarding")
private fun PlayerSheetsHost(
  viewModel: PlayerViewModel,
  chapters: ImmutableList<Segment>,
  currentChapter: Int,
  decoder: Decoder,
  playbackSpeed: Float,
  onOpenSheet: (Sheets) -> Unit,
  onOpenPanel: (Panels) -> Unit,
) {
  val playerPreferences = App.graph.playerPreferences
  val playerManager = viewModel.playerManager
  val sheetShown by viewModel.sheetShown.collectAsState()
  val subtitles by playerManager.tracks.subtitles.collectAsState()
  val audioTracks by playerManager.tracks.audio.collectAsState()
  val sleepTimerTimeRemaining by playerManager.playback.sleepTimerRemaining.collectAsState()
  val speedPresets by playerPreferences.speedPresets.collectAsState()
  val backgroundPlayback by playerPreferences.automaticBackgroundPlayback.collectAsState()
  val statisticsPage by playerManager.video.statisticsPage.collectAsState()
  val audioChannels by playerManager.audio.channels.collectAsState()
  val pitchCorrection by playerManager.audio.pitchCorrection.collectAsState()
  val customButtons by viewModel.customButtons.collectAsState()

  PlayerSheets(
    sheetShown = sheetShown,
    subtitles = subtitles,
    onAddSubtitle = playerManager.tracks::addSubtitle,
    onSelectSubtitle = playerManager.tracks::selectSubtitle,
    audioTracks = audioTracks,
    onAddAudio = playerManager.tracks::addAudio,
    onSelectAudio = { playerManager.tracks.toggleAudio(it.id) },
    chapter = chapters.getOrNull(currentChapter),
    chapters = chapters,
    onSeekToChapter = playerManager.playback::seekToChapter,
    decoder = decoder,
    onUpdateDecoder = playerManager.video::setDecoder,
    speed = playbackSpeed,
    onSpeedChange = { playerManager.playback.setSpeed(it.toFixed(2)) },
    onMakeDefaultSpeed = { playerManager.playback.setDefaultSpeed(it.toFixed(2)) },
    onAddSpeedPreset = { playerPreferences.speedPresets += it.toFixed(2).toString() },
    onRemoveSpeedPreset = { playerPreferences.speedPresets -= it.toFixed(2).toString() },
    onResetSpeedPresets = playerPreferences.speedPresets::delete,
    speedPresets = speedPresets.map { it.toFloat() }.sorted(),
    onResetDefaultSpeed = playerManager.playback::resetSpeed,
    backgroundPlayback = backgroundPlayback,
    statisticsPage = statisticsPage,
    audioChannels = audioChannels,
    sleepTimerTimeRemaining = sleepTimerTimeRemaining,
    onStartSleepTimer = playerManager.playback::startSleepTimer,
    onBackgroundPlaybackChange = playerPreferences.automaticBackgroundPlayback::set,
    onStatisticsPageChange = playerManager.video::setStatisticsPage,
    onAudioChannelsChange = playerManager.audio::setChannels,
    onCustomButtonClick = playerManager::runCustomButton,
    onCustomButtonLongClick = { playerManager.runCustomButton(it, longPress = true) },
    buttons = customButtons.getButtons().toImmutableList(),
    onOpenPanel = onOpenPanel,
    onPitchCorrectionChange = playerManager.audio::setPitchCorrection,
    pitchCorrection = pitchCorrection,
    onDismissRequest = { onOpenSheet(Sheets.None) },
  )
}

@Composable
@Suppress("ViewModelForwarding")
private fun PlayerPanelsHost(viewModel: PlayerViewModel, onOpenPanel: (Panels) -> Unit) {
  val subtitles = viewModel.playerManager.subtitles
  val audio = viewModel.playerManager.audio
  val video = viewModel.playerManager.video
  val panel by viewModel.panelShown.collectAsState()
  var subtitleColorType by remember { mutableStateOf(SubColorType.Text) }
  val currentSubtitleColor by subtitles.colors.getValue(subtitleColorType).collectAsState()
  val debandSettings = video.debandSettings.mapValues { it.value.collectAsState().value }
  val filterValues = video.filters.mapValues { it.value.collectAsState().value }

  PlayerPanels(
    panelShown = panel,
    onDismissRequest = { onOpenPanel(Panels.None) },
    isBold = subtitles.bold.collectAsState().value,
    isItalic = subtitles.italic.collectAsState().value,
    subJustify = subtitles.justification.collectAsState().value,
    subFont = subtitles.font.collectAsState().value,
    subFontSize = subtitles.fontSize.collectAsState().value,
    subBorderStyle = subtitles.borderStyle.collectAsState().value,
    subBorderSize = subtitles.borderSize.collectAsState().value,
    subShadowOffset = subtitles.shadowOffset.collectAsState().value,
    subColor = subtitleColorType,
    currentSubtitleColor = currentSubtitleColor,
    overrideAssSubs = subtitles.overrideAss.collectAsState().value,
    subScale = subtitles.scale.collectAsState().value,
    subPos = subtitles.position.collectAsState().value,
    onSubBoldChange = subtitles::setBold,
    onSubItalicChange = subtitles::setItalic,
    onSubJustifyChange = subtitles::setJustification,
    onSubFontChange = subtitles::setFont,
    onSubFontSizeChange = subtitles::setFontSize,
    onSubBorderStyleChange = subtitles::setBorderStyle,
    onSubBorderSizeChange = subtitles::setBorderSize,
    onSubShadowOffsetChange = subtitles::setShadowOffset,
    onSubColorChange = { subtitles.setColor(subtitleColorType, it) },
    onOverrideAssSubsChange = subtitles::setOverrideAss,
    onSubScaleChange = subtitles::setScale,
    onSubPosChange = subtitles::setPosition,
    onSubColorTypeChange = { subtitleColorType = it },
    onSubColorReset = { subtitles.resetColor(subtitleColorType) },
    onSubtitleSettingsReset = subtitles::resetTypography,
    onSubtitleMiscReset = subtitles::resetMisc,
    subDelayMsPrimary = subtitles.delayMs.collectAsState().value,
    subDelayMsSecondary = subtitles.secondaryDelayMs.collectAsState().value,
    subSpeed = subtitles.speed.collectAsState().value,
    onSubDelayPrimaryChange = subtitles::setDelay,
    onSubDelaySecondaryChange = subtitles::setSecondaryDelay,
    onSubSpeedChange = subtitles::setSpeed,
    onSubDelayApply = subtitles::saveDelaysAsDefault,
    onSubDelayReset = subtitles::resetTiming,
    audioDelayMs = audio.delayMs.collectAsState().value,
    onAudioDelayChange = audio::setDelay,
    onAudioDelayApply = audio::saveDelayAsDefault,
    onAudioDelayReset = audio::resetDelay,
    onDebandChange = video::setDebanding,
    onDebandReset = video::resetDebanding,
    onDebandSettingsChange = video::setDebandSetting,
    onVideoFilterChange = video::setFilter,
    onFilterReset = video::resetFilters,
    deband = video.debanding.collectAsState().value,
    isGpuNextEnabled = video.isGpuNext.collectAsState().value,
    filterValue = { filterValues[it] ?: 0 },
    debandSettings = { debandSettings[it] ?: 0 },
    modifier = Modifier,
  )
}

fun <T> playerControlsExitAnimationSpec(): FiniteAnimationSpec<T> = tween(
  durationMillis = 300,
  easing = FastOutSlowInEasing,
)

fun <T> playerControlsEnterAnimationSpec(): FiniteAnimationSpec<T> = tween(
  durationMillis = 100,
  easing = LinearOutSlowInEasing,
)


  

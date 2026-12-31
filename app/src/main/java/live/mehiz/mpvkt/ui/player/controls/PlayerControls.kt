package live.mehiz.mpvkt.ui.player.controls

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import live.mehiz.mpvkt.ui.player.controls.components.ControlsButton
import live.mehiz.mpvkt.ui.player.controls.components.ThumbnailPreview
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

private val YoutubeDecelerateEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
private val YoutubeAccelerateEasing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
private val CapsuleDarkBg = Color.Black.copy(alpha = 0.56f)
private val YoutubeRed = Color(0xFFFF0000)

@OptIn(ExperimentalMaterial3Api::class)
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
  val invertDuration by playerPreferences.invertDuration.collectAsState()
  val activity = LocalActivity.current as? PlayerActivity
  val isInPip = activity?.isInPictureInPictureMode == true

  var showYoutubeGearSheet by remember { mutableStateOf(false) }

  // Koreografi Bertahap 1-per-1: Garis Seekbar -> Dot Merah Kecil -> Kapsul Menelan Dot -> Vice Versa
  val scope = rememberCoroutineScope()
  var stickyTrackVisible by remember { mutableStateOf(false) }
  var stickyDotVisible by remember { mutableStateOf(false) }
  var activePillAction by remember { mutableStateOf(StickyPillAction.NONE) }
  val pillLabelScale = remember { Animatable(0.55f) }
  val pillLabelAlpha = remember { Animatable(0f) }
  var pillSequenceJob by remember { mutableStateOf<Job?>(null) }

  fun triggerStickyPillSequence(action: StickyPillAction) {
    pillSequenceJob?.cancel()
    pillSequenceJob = scope.launch {
      // MASUK 1: Garis seekbar (putih + merah progres) muncul duluan
      stickyTrackVisible = true
      stickyDotVisible = false
      activePillAction = StickyPillAction.NONE
      pillLabelScale.snapTo(0.55f)
      pillLabelAlpha.snapTo(0f)
      delay(90)

      // MASUK 2: Dot merah kecil muncul sedikit lebih besar dari garis seekbar
      stickyDotVisible = true
      delay(110)

      // MASUK 3: Kapsul merah mekar menelan dot merah kecil tersebut
      activePillAction = action
      launch { pillLabelAlpha.animateTo(1f, tween(140, easing = YoutubeDecelerateEasing)) }
      pillLabelScale.animateTo(
        targetValue = 1.0f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
      )

      // Tahan terbaca jelas (420ms)
      delay(420)

      // KELUAR 1 (Vice Versa): Teks memudar & kapsul menyusut mengeluarkan kembali dot merah kecil
      launch { pillLabelScale.animateTo(0.75f, tween(220, easing = YoutubeAccelerateEasing)) }
      pillLabelAlpha.animateTo(0f, tween(220, easing = YoutubeAccelerateEasing))
      activePillAction = StickyPillAction.NONE

      // KELUAR 2: Jeda dot merah kecil tetap menempel di garis seekbar (320ms)
      delay(320)
      stickyDotVisible = false

      // KELUAR 3: Jeda garis seekbar lurus tetap terlihat (240ms) lalu menghilang bersih
      delay(240)
      stickyTrackVisible = false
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

  LaunchedEffect(isInPip) {
    if (isInPip) {
      showYoutubeGearSheet = false
      viewModel.hideControls()
    }
  }

  LaunchedEffect(
    controlsShown,
    paused,
    seekbarDragPosition,
    resetControls,
    showYoutubeGearSheet,
  ) {
    if (controlsShown && !paused && seekbarDragPosition == null && !showYoutubeGearSheet) {
      delay(playerTimeToDisappear.toLong().milliseconds)
      viewModel.hideControls()
    }
  }
  val transparentOverlay by animateFloatAsState(
    if (controlsShown && !areControlsLocked && !isInPip) .75f else 0f,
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
              Pair(.22f, Color.Transparent),
              Pair(.68f, Color.Transparent),
              Pair(1f, Color.Black),
            ),
            alpha = transparentOverlay,
          )
          .padding(horizontal = MaterialTheme.spacing.medium),
      ) {
        val (topLeftControls, topRightControls) = createRefs()
        val (volumeSlider, brightnessSlider) = createRefs()
        val unlockControlsButton = createRef()
        val bottomDock = createRef()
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

        // Slider Brightness Ukuran Default mpvKt + Warna Merah Reguler
        AnimatedVisibility(
          visible = isBrightnessSliderShown && !isInPip,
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
        ) {
          DefaultSizedRedVerticalSlider(
            progress = brightness.coerceIn(0f, 1f),
            label = "${(brightness * 100).roundToInt()}",
            icon = Icons.Rounded.BrightnessHigh,
          )
        }

        // Slider Volume Ukuran Default mpvKt + Warna Merah Reguler
        AnimatedVisibility(
          visible = isVolumeSliderShown && !isInPip,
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
          val maxTotalVolume = viewModel.maxVolume.coerceAtLeast(1)
          val volProgress = if (mpvVolume > 100 && volumeBoostingCap > 0) {
            (mpvVolume.toFloat() / (100 + volumeBoostingCap).toFloat()).coerceIn(0f, 1f)
          } else {
            (volume.toFloat() / maxTotalVolume.toFloat()).coerceIn(0f, 1f)
          }
          val volText = if (mpvVolume > 100) "$mpvVolume%" else "$volume"
          DefaultSizedRedVerticalSlider(
            progress = volProgress,
            label = volText,
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
          )
        }

        AnimatedVisibility(
          visible = controlsShown && areControlsLocked && !isInPip,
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

        // Kontrol Tengah: Play/Pause Lebih Besar (78dp) + Prev/Next Auto-Detect (56dp)
        val hasPreviousItem = chapters.isNotEmpty() && currentChapter > 0
        val hasNextItem = chapters.isNotEmpty() && currentChapter < chapters.lastIndex

        AnimatedVisibility(
          visible = !isInPip && ((controlsShown && !areControlsLocked) || gestureSeekAmount != null || pausedForCache),
          enter = fadeIn(tween(180, easing = YoutubeDecelerateEasing)) + scaleIn(tween(180, easing = YoutubeDecelerateEasing), initialScale = 0.88f),
          exit = fadeOut(tween(200, easing = YoutubeAccelerateEasing)) + scaleOut(tween(200, easing = YoutubeAccelerateEasing), targetScale = 0.92f),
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
                modifier = Modifier.size(64.dp),
                color = Color.White,
                trackColor = YoutubeRed,
                strokeWidth = 5.dp,
              )
            }

            controlsShown && !areControlsLocked -> {
              Row(
                horizontalArrangement = Arrangement.spacedBy(34.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (hasPreviousItem) {
                  MinimalCenterButton(
                    sizeDp = 56,
                    onClick = {
                      resetControls = !resetControls
                      playback.seekToChapter(currentChapter - 1)
                    },
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.SkipPrevious,
                      contentDescription = "Previous",
                      tint = Color.White,
                      modifier = Modifier.size(32.dp),
                    )
                  }
                }

                MinimalCenterButton(
                  sizeDp = 78,
                  onClick = {
                    resetControls = !resetControls
                    viewModel.pauseUnpause()
                  },
                ) {
                  AnimatedContent(
                    targetState = paused,
                    transitionSpec = {
                      (fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.7f))
                        .togetherWith(fadeOut(tween(140)) + scaleOut(tween(140), targetScale = 0.7f))
                    },
                    label = "play_pause_transition",
                  ) { isPaused ->
                    Icon(
                      imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                      contentDescription = "Play/Pause",
                      tint = Color.White,
                      modifier = Modifier.size(44.dp),
                    )
                  }
                }

                if (hasNextItem) {
                  MinimalCenterButton(
                    sizeDp = 56,
                    onClick = {
                      resetControls = !resetControls
                      playback.seekToChapter(currentChapter + 1)
                    },
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.SkipNext,
                      contentDescription = "Next",
                      tint = Color.White,
                      modifier = Modifier.size(32.dp),
                    )
                  }
                }
              }
            }
          }
        }
                // Seekbar terkunci pada satu ketinggian (bottom = 64.dp) agar tidak turun ke bawah saat memudar hilang
        val isSeekbarVisible = !areControlsLocked && !isInPip && (controlsShown || seekBarShown || stickyTrackVisible)
        AnimatedVisibility(
          visible = isSeekbarVisible,
          enter = fadeIn(tween(150, easing = YoutubeDecelerateEasing)),
          exit = fadeOut(tween(340, easing = YoutubeAccelerateEasing)),
          modifier = Modifier
            .navigationBarsPadding()
            .constrainAs(seekbar) {
              bottom.linkTo(parent.bottom, 64.dp)
              start.linkTo(parent.start)
              end.linkTo(parent.end)
              width = Dimension.fillToConstraints
            },
        ) {
          val preciseSeeking by playerPreferences.preciseSeeking.collectAsState()
          StickyInlineRedSeekbar(
            position = seekPreviewPosition ?: position.toFloat(),
            duration = duration.toFloat(),
            invertDuration = invertDuration,
            onToggleInvertDuration = {
              resetControls = !resetControls
              playerPreferences.invertDuration.set(!invertDuration)
            },
            showDot = controlsShown || stickyDotVisible || seekbarDragPosition != null,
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

        // Deretan Kapsul Bawah: Kiri (Lock, Rotate, 1.00x) | Kanan (Stretch/Aspect lalu PiP di paling kanan)
        AnimatedVisibility(
          visible = controlsShown && !areControlsLocked && !isInPip,
          enter = fadeIn(tween(180, easing = YoutubeDecelerateEasing)),
          exit = fadeOut(tween(220, easing = YoutubeAccelerateEasing)),
          modifier = Modifier
            .navigationBarsPadding()
            .constrainAs(bottomDock) {
              bottom.linkTo(parent.bottom, 14.dp)
              start.linkTo(parent.start)
              end.linkTo(parent.end)
              width = Dimension.fillToConstraints
            },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Sisi Kiri: Lock, Rotate, Speed Cepat
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CapsuleIconButton(
                icon = Icons.Rounded.LockOpen,
                contentDescription = "Lock",
                onClick = {
                  resetControls = !resetControls
                  viewModel.lockControls()
                },
              )
              CapsuleIconButton(
                icon = Icons.Rounded.ScreenRotation,
                contentDescription = "Rotate",
                onClick = {
                  resetControls = !resetControls
                  viewModel.cycleScreenRotations()
                },
              )
              val quickSpeeds = listOf(1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
              CapsuleTextButton(
                text = String.format("%.2fx", playbackSpeed),
                icon = Icons.Rounded.Speed,
                onClick = {
                  resetControls = !resetControls
                  val nextSpeed = quickSpeeds.firstOrNull { it > playbackSpeed + 0.04f } ?: 1.0f
                  playback.setSpeed(nextSpeed)
                  playback.setDefaultSpeed(nextSpeed)
                },
              )
            }

            // Sisi Kanan: Stretch/Aspect dulu, lalu PiP di paling kanan
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val aspectLabel = when (aspectRatio) {
                VideoAspect.Fit -> "Fit"
                VideoAspect.Stretch -> "Stretch"
                VideoAspect.Crop -> "Crop"
              }
              CapsuleTextButton(
                text = aspectLabel,
                icon = Icons.Rounded.AspectRatio,
                onClick = {
                  resetControls = !resetControls
                  viewModel.changeVideoAspect(
                    when (aspectRatio) {
                      VideoAspect.Fit -> VideoAspect.Stretch
                      VideoAspect.Stretch -> VideoAspect.Crop
                      VideoAspect.Crop -> VideoAspect.Fit
                    },
                  )
                },
              )
              if (activity?.isPipSupported == true) {
                CapsuleIconButton(
                  icon = Icons.Rounded.PictureInPictureAlt,
                  contentDescription = "PiP",
                  onClick = {
                    viewModel.hideControls()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                      activity.enterPictureInPictureMode(activity.createPipParams())
                    } else {
                      @Suppress("DEPRECATION")
                      activity.enterPictureInPictureMode()
                    }
                  },
                )
              }
            }
          }
        }

        ThumbnailPreview(
          thumbnailer = thumbnailer,
          visible = seekPreviewPosition != null && !isInPip,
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

        // Baris Atas Kiri: Kapsul Bulat Back + Judul Video Bersih
        val mediaTitle by playback.mediaTitle.collectAsState()
        AnimatedVisibility(
          visible = controlsShown && !areControlsLocked && !isInPip,
          enter = fadeIn(tween(180, easing = YoutubeDecelerateEasing)),
          exit = fadeOut(tween(220, easing = YoutubeAccelerateEasing)),
          modifier = Modifier
            .statusBarsPadding()
            .constrainAs(topLeftControls) {
              top.linkTo(parent.top, 12.dp)
              start.linkTo(parent.start)
              end.linkTo(topRightControls.start, 10.dp)
              width = Dimension.fillToConstraints
            },
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CapsuleIconButton(
              icon = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
              onClick = onBackPress,
            )
            Text(
              text = mediaTitle,
              color = Color.White,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = MaterialTheme.typography.titleSmall.copy(
                shadow = Shadow(Color.Black.copy(alpha = 0.75f), blurRadius = 6f),
              ),
            )
          }
        }

        // Baris Atas Kanan: Kapsul Hitam Terpadu 3 Item (SW->HW->HW+, Sub CC, Gear)
        AnimatedVisibility(
          visible = controlsShown && !areControlsLocked && !isInPip,
          enter = fadeIn(tween(180, easing = YoutubeDecelerateEasing)),
          exit = fadeOut(tween(220, easing = YoutubeAccelerateEasing)),
          modifier = Modifier
            .statusBarsPadding()
            .constrainAs(topRightControls) {
              top.linkTo(parent.top, 12.dp)
              end.linkTo(parent.end)
            },
        ) {
          Row(
            modifier = Modifier
              .height(40.dp)
              .clip(CircleShape)
              .background(CapsuleDarkBg)
              .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            val decoderLabel = when (decoder) {
              Decoder.SW -> "SW"
              Decoder.HW -> "HW"
              Decoder.HWPlus -> "HW+"
              else -> decoder.name
            }
            Box(
              modifier = Modifier
                .height(30.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .combinedClickable(
                  onClick = {
                    resetControls = !resetControls
                    val nextDecoder = when (decoder) {
                      Decoder.SW -> Decoder.HW
                      Decoder.HW -> Decoder.HWPlus
                      else -> Decoder.SW
                    }
                    playerManager.video.setDecoder(nextDecoder)
                  },
                  onLongClick = { onOpenSheet(Sheets.Decoders) },
                )
                .padding(horizontal = 11.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = decoderLabel,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
              )
            }

            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .combinedClickable(
                  onClick = { onOpenSheet(Sheets.SubtitleTracks) },
                  onLongClick = { onOpenPanel(Panels.SubtitleSettings) },
                ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Subtitles,
                contentDescription = "Subtitles",
                tint = Color.White,
                modifier = Modifier.size(21.dp),
              )
            }

            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable {
                  resetControls = !resetControls
                  showYoutubeGearSheet = true
                },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                tint = Color.White,
                modifier = Modifier.size(21.dp),
              )
            }
          }
        }
      }
    }
        // Bottom Sheet Gear Mimikri YouTube
    if (showYoutubeGearSheet && !isInPip) {
      val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
      val decoderText = when (decoder) {
        Decoder.SW -> "SW"
        Decoder.HW -> "HW"
        Decoder.HWPlus -> "HW+"
        else -> decoder.name
      }
      ModalBottomSheet(
        onDismissRequest = { showYoutubeGearSheet = false },
        sheetState = sheetState,
        containerColor = Color(0xFF1C1C1E),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
        ) {
          YoutubeGearSheetRow(
            icon = Icons.Rounded.Tune,
            title = "Kualitas video",
            trailingValue = "$decoderText / Grafik",
            onClick = {
              showYoutubeGearSheet = false
              onOpenSheet(Sheets.More)
            },
          )
          YoutubeGearSheetRow(
            icon = Icons.Rounded.Speed,
            title = "Kecepatan pemutaran",
            trailingValue = String.format("%.2fx", playbackSpeed),
            onClick = {
              showYoutubeGearSheet = false
              onOpenSheet(Sheets.PlaybackSpeed)
            },
          )
          YoutubeGearSheetRow(
            icon = Icons.Rounded.Subtitles,
            title = "Teks",
            trailingValue = null,
            onClick = {
              showYoutubeGearSheet = false
              onOpenSheet(Sheets.SubtitleTracks)
            },
          )
          YoutubeGearSheetRow(
            icon = Icons.Rounded.Audiotrack,
            title = "Trek Audio",
            trailingValue = "Audio",
            onClick = {
              showYoutubeGearSheet = false
              onOpenSheet(Sheets.AudioTracks)
            },
          )
          if (chapters.isNotEmpty()) {
            YoutubeGearSheetRow(
              icon = Icons.AutoMirrored.Rounded.List,
              title = chapters.getOrNull(currentChapter)?.name ?: "Bab / Chapters",
              trailingValue = "${currentChapter + 1}/${chapters.size}",
              onClick = {
                showYoutubeGearSheet = false
                onOpenSheet(Sheets.Chapters)
              },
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
private fun YoutubeGearSheetRow(
  icon: ImageVector,
  title: String,
  trailingValue: String?,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.weight(1f),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = Color.White,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = title,
        color = Color.White,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (trailingValue != null) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = trailingValue,
          color = Color.White.copy(alpha = 0.65f),
          fontSize = 13.sp,
        )
        Icon(
          imageVector = Icons.Rounded.ChevronRight,
          contentDescription = null,
          tint = Color.White.copy(alpha = 0.65f),
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun MinimalCenterButton(
  sizeDp: Int,
  onClick: () -> Unit,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = Modifier
      .size(sizeDp.dp)
      .clip(CircleShape)
      .background(Color.Black.copy(alpha = 0.44f))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

@Composable
private fun CapsuleIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .size(40.dp)
      .clip(CircleShape)
      .background(CapsuleDarkBg)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = Color.White,
      modifier = Modifier.size(21.dp),
    )
  }
}

@Composable
private fun CapsuleTextButton(
  text: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .height(40.dp)
      .clip(CircleShape)
      .background(CapsuleDarkBg)
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = text,
      tint = Color.White,
      modifier = Modifier.size(19.dp),
    )
    Text(
      text = text,
      color = Color.White,
      fontSize = 12.sp,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun DefaultSizedRedVerticalSlider(
  progress: Float,
  label: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 80),
    label = "default_red_slider_progress",
  )
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(28.dp))
      .background(CapsuleDarkBg)
      .padding(horizontal = 12.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = label,
      color = Color.White,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
    )
    Box(
      modifier = Modifier
        .width(12.dp)
        .height(170.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.24f)),
      contentAlignment = Alignment.BottomCenter,
    ) {
      // Arah reguler: terisi dari bawah ke atas dengan warna merah
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight(animatedProgress)
          .clip(CircleShape)
          .background(YoutubeRed),
      )
    }
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
private fun StickyInlineRedSeekbar(
  position: Float,
  duration: Float,
  invertDuration: Boolean,
  onToggleInvertDuration: () -> Unit,
  showDot: Boolean,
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

  val leftTimeText = if (invertDuration) {
    "-${Utils.prettyTime((safeDuration - safePosition).roundToInt())}"
  } else {
    Utils.prettyTime(safePosition.roundToInt())
  }

  Column(modifier = modifier.fillMaxWidth()) {
    // Kapsul Waktu: Klik untuk toggle Remaining Time (-02:26 / 10:34) <-> Elapsed Time (08:08 / 10:34)
    Box(
      modifier = Modifier
        .padding(bottom = 8.dp)
        .height(28.dp)
        .clip(CircleShape)
        .background(CapsuleDarkBg)
        .clickable(onClick = onToggleInvertDuration)
        .padding(horizontal = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "$leftTimeText / ${Utils.prettyTime(safeDuration.roundToInt())}",
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
      )
    }

    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    val isCapsuleOpen = activeAction != StickyPillAction.NONE

    // Ukuran bertahap: Dot merah bulat kecil (13dp) -> Kapsul bulat penuh (CircleShape) pendek 50dp (-10/+10) vs panjang 68dp (2X »)
    val targetWidthDp = when {
      activeAction == StickyPillAction.FAST_2X -> 68.dp
      activeAction == StickyPillAction.REWIND_10 || activeAction == StickyPillAction.FORWARD_10 -> 50.dp
      showDot -> 13.dp
      else -> 0.dp
    }
    val targetHeightDp = when {
      isCapsuleOpen -> 26.dp
      showDot -> 13.dp
      else -> 0.dp
    }

    val pillWidthDp by animateDpAsState(
      targetValue = targetWidthDp,
      animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow,
      ),
      label = "capsule_width",
    )
    val pillHeightDp by animateDpAsState(
      targetValue = targetHeightDp,
      animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow,
      ),
      label = "capsule_height",
    )
    val pillWidthPx = with(density) { pillWidthDp.toPx() }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(30.dp)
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
      // 1. Garis latar putih transparan seekbar (4dp)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.30f)),
      )
      // 2. Garis progres merah yang sudah dilewati (4dp)
      Box(
        modifier = Modifier
          .fillMaxWidth(progress)
          .height(4.dp)
          .clip(CircleShape)
          .background(YoutubeRed),
      )

      // 3. Dot merah kecil (13dp) yang ditelan kapsul bulat (CircleShape 26dp) dengan jangkar tengah presisi
      if (pillWidthDp > 0.dp && pillHeightDp > 0.dp) {
        val anchorX = trackWidthPx * progress
        val maxOffset = (trackWidthPx - pillWidthPx).coerceAtLeast(0f)
        val centeredOffsetX = (anchorX - (pillWidthPx / 2f)).coerceIn(0f, maxOffset).roundToInt()

        Box(
          modifier = Modifier
            .offset { IntOffset(centeredOffsetX, 0) }
            .width(pillWidthDp)
            .height(pillHeightDp)
            .clip(CircleShape)
            .background(YoutubeRed),
          contentAlignment = Alignment.Center,
        ) {
          if (isCapsuleOpen) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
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
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                )
                StickyPillAction.FORWARD_10 -> Text(
                  text = "+10",
                  color = Color.White,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                )
                StickyPillAction.FAST_2X -> {
                  Text(
                    text = "2X",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                  )
                  Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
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
  easing = YoutubeAccelerateEasing,
)

fun <T> playerControlsEnterAnimationSpec(): FiniteAnimationSpec<T> = tween(
  durationMillis = 150,
  easing = YoutubeDecelerateEasing,
)

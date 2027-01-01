pausedForCache && showLoadingCircle -> {
              Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                  modifier = Modifier.size(76.dp),
                  color = Color(0xFFFF0033),
                  trackColor = Color.White.copy(alpha = 0.25f),
                  strokeWidth = 5.dp,
                )
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                )
              }
            }

            controlsShown && !areControlsLocked -> Image(
              painter = rememberAnimatedVectorPainter(icon, !paused),
              modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .clickable(
                  interaction,
                  ripple(),
                  onClick = viewModel::pauseUnpause,
                )
                .padding(MaterialTheme.spacing.medium),
              contentDescription = null,
            )
          }
        }

        AnimatedVisibility(
          visible = (controlsShown || seekBarShown || isSeekSoloActive || doubleTapSeekAmount != 0 || (currentPlayerUpdate is PlayerUpdates.MultipleSpeed)) && !areControlsLocked,
          enter = if (!reduceMotion) {
            slideInVertically(playerControlsEnterAnimationSpec()) { it } +
              fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit = if (!reduceMotion) {
            slideOutVertically(playerControlsExitAnimationSpec()) { it } +
              fadeOut(playerControlsExitAnimationSpec())
          } else {
            fadeOut(playerControlsExitAnimationSpec())
          },
          modifier = Modifier.constrainAs(seekbar) {
            bottom.linkTo(parent.bottom, spacing.medium)
          },
        ) {
          val invertDuration by playerPreferences.invertDuration.collectAsState()
          val readAhead by playback.readAhead.collectAsState()
          val preciseSeeking by playerPreferences.preciseSeeking.collectAsState()
          SeekbarWithTimers(
            position = seekPreviewPosition ?: position.toFloat(),
            duration = duration.toFloat(),
            readAheadValue = readAhead,
            onValueChange = { seekbarDragPosition = it },
            onValueChangeFinished = {
              seekbarDragPosition?.let { viewModel.seekTo(it.roundToInt(), preciseSeeking) }
              seekbarDragPosition = null
            },
            timersInverted = Pair(false, invertDuration),
            durationTimerOnCLick = { playerPreferences.invertDuration.set(!invertDuration) },
            positionTimerOnClick = {},
            chapters = chapters,
            doubleTapSeekAmount = doubleTapSeekAmount,
            is2xActive = is2xActive,
            onSeekOverlayActiveChange = { isSeekSoloActive = it },
          )
        }

        ThumbnailPreview(
          thumbnailer = thumbnailer,
          visible = seekPreviewPosition != null && !isSeekSoloActive,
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
          controlsShown && !areControlsLocked && !isSeekSoloActive,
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

        AnimatedVisibility(
          controlsShown && !areControlsLocked && !isSeekSoloActive,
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
        val customButtonTitle by viewModel.primaryButtonTitle.collectAsState()
        AnimatedVisibility(
          controlsShown && !areControlsLocked && !isSeekSoloActive && !is2xActive,
          enter = if (!reduceMotion) {
            slideInHorizontally(playerControlsEnterAnimationSpec()) { it } +
              fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit = fadeOut(tween(durationMillis = 280, delayMillis = 150)),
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

        AnimatedVisibility(
          controlsShown && !areControlsLocked && !isSeekSoloActive && !is2xActive,
          enter = if (!reduceMotion) {
            slideInHorizontally(playerControlsEnterAnimationSpec()) { -it } +
              fadeIn(playerControlsEnterAnimationSpec())
          } else {
            fadeIn(playerControlsEnterAnimationSpec())
          },
          exit = fadeOut(tween(durationMillis = 280, delayMillis = 150)),
          modifier = Modifier.constrainAs(bottomLeftControls) {
            bottom.linkTo(seekbar.top)
            start.linkTo(seekbar.start)
            width = Dimension.fillToConstraints
            end.linkTo(bottomRightControls.start)
          },
        ) {
          val showChapterIndicator by playerPreferences.currentChaptersIndicator.collectAsState()
          BottomLeftPlayerControls(
            playbackSpeed = playbackSpeed,
            showChapterIndicator = showChapterIndicator,
            currentChapter = chapters.getOrNull(currentChapter),
            onLockControls = viewModel::lockControls,
            onCycleRotation = viewModel::cycleScreenRotations,
            onPlaybackSpeedChange = {
              playback.setSpeed(it)
              playback.setDefaultSpeed(it)
            },
            onOpenSheet = onOpenSheet,
          )
        }
      }
    }
    PlayerSheetsHost(viewModel, chapters, currentChapter, decoder, playbackSpeed, onOpenSheet, onOpenPanel)
    PlayerPanelsHost(viewModel, onOpenPanel)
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

        LaunchedEffect(volume, mpvVolume, isVolumeSliderShown) {
          delay(2000)
          if (isVolumeSliderShown) viewModel.isVolumeSliderShown.update { false }
        }
        LaunchedEffect(brightness, isBrightnessSliderShown) {
          delay(2000)
          if (isBrightnessSliderShown) viewModel.isBrightnessSliderShown.update { false }
        }

        // Slider Brightness dari Commit #22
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
          BrightnessSlider(brightness, 0f..1f)
        }

        // Slider Volume dari Commit #22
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
          val boostCap by audioPreferences.volumeBoostCap.collectAsState()
          val displayVolumeAsPercentage by playerPreferences.displayVolumeAsPercentage.collectAsState()
          VolumeSlider(
            volume,
            mpvVolume = mpvVolume,
            range = 0..viewModel.maxVolume,
            boostRange = if (boostCap > 0) 0..audioPreferences.volumeBoostCap.get() else null,
            displayAsPercentage = displayVolumeAsPercentage,
          )
        }

        // Tombol Lock / Unlock dari Commit #22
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
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.6f)),
          )
        }

        // Kontrol Tengah: Play/Pause Commit #22 + Loading Merah Luar dengan 2 Panah Putih Saling Mengejar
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
          val icon = AnimatedImageVector.animatedVectorResource(R.drawable.anim_play_to_pause)
          val interaction = remember { MutableInteractionSource() }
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
              RedChasingArrowsLoader(modifier = Modifier.size(72.dp))
            }

            controlsShown && !areControlsLocked -> {
              Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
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

                Image(
                  painter = rememberAnimatedVectorPainter(icon, !paused),
                  modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .clickable(
                      interaction,
                      ripple(),
                      onClick = {
                        resetControls = !resetControls
                        viewModel.pauseUnpause()
                      },
                    )
                    .padding(MaterialTheme.spacing.medium),
                  contentDescription = "Play/Pause",
                )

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

        // Seekbar dengan ruang aman 26.dp kiri-kanan agar pil merah mekar simetris di tengah dot
        val isSeekbarVisible = !areControlsLocked && !isInPip && (controlsShown || seekBarShown || stickyTrackVisible)
        AnimatedVisibility(
          visible = isSeekbarVisible,
          enter = fadeIn(tween(150, easing = YoutubeDecelerateEasing)),
          exit = fadeOut(tween(340, easing = YoutubeAccelerateEasing)),
          modifier = Modifier
            .navigationBarsPadding()
            .constrainAs(seekbar) {
              bottom.linkTo(parent.bottom, 64.dp)
              start.linkTo(parent.start, 26.dp)
              end.linkTo(parent.end, 26.dp)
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
            showDuration = controlsShown && !isDurationHiddenForPill,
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

        // Deretan Kapsul Bawah: Kiri (Lock, Rotate, Speed) | Kanan (PiP di dalam, Stretch/Aspect di paling ujung kanan)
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

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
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
private fun RedChasingArrowsLoader(modifier: Modifier = Modifier) {
  val infiniteTransition = rememberInfiniteTransition(label = "red_chasing_arrows")
  val rotationAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1050, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "loader_spin",
  )

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val outerStroke = 4.5.dp.toPx()
    val outerRadius = (size.minDimension / 2f) - outerStroke

    // 1. Cincin luar merah penuh (#FF0000) dengan latar gelap tipis
    drawCircle(
      color = Color.Black.copy(alpha = 0.45f),
      radius = outerRadius,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = YoutubeRed,
      radius = outerRadius,
      center = Offset(cx, cy),
      style = Stroke(width = outerStroke),
    )

    // 2. Dua panah lengkung putih di dalam yang berputar saling mengejar
    val innerRadius = outerRadius * 0.56f
    val innerStroke = 3.2.dp.toPx()
    val arcBoxTopLeft = Offset(cx - innerRadius, cy - innerRadius)
    val arcBoxSize = Size(innerRadius * 2f, innerRadius * 2f)

    rotate(degrees = rotationAngle, pivot = Offset(cx, cy)) {
      val sweeps = listOf(0f, 180f)
      for (baseDeg in sweeps) {
        val sweepDeg = 128f
        drawArc(
          color = Color.White,
          startAngle = baseDeg,
          sweepAngle = sweepDeg,
          useCenter = false,
          topLeft = arcBoxTopLeft,
          size = arcBoxSize,
          style = Stroke(width = innerStroke, cap = StrokeCap.Round),
        )

        val endRad = Math.toRadians((baseDeg + sweepDeg).toDouble())
        val tipX = cx + (innerRadius * cos(endRad)).toFloat()
        val tipY = cy + (innerRadius * sin(endRad)).toFloat()
        val tangentRad = endRad + (Math.PI / 2.0)
        val arrowLen = 6.5.dp.toPx()
        val arrowWing = 4.2.dp.toPx()

        val p1 = Offset(
          tipX + (arrowLen * cos(tangentRad)).toFloat(),
          tipY + (arrowLen * sin(tangentRad)).toFloat(),
        )
        val p2 = Offset(
          tipX + (arrowWing * cos(endRad)).toFloat(),
          tipY + (arrowWing * sin(endRad)).toFloat(),
        )
        val p3 = Offset(
          tipX - (arrowWing * cos(endRad)).toFloat(),
          tipY - (arrowWing * sin(endRad)).toFloat(),
        )

        val headPath = Path().apply {
          moveTo(p1.x, p1.y)
          lineTo(p2.x, p2.y)
          lineTo(p3.x, p3.y)
          close()
        }
        drawPath(path = headPath, color = Color.White)
      }
    }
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
private fun StickyInlineRedSeekbar(
  position: Float,
  duration: Float,
  invertDuration: Boolean,
  onToggleInvertDuration: () -> Unit,
  showDuration: Boolean,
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
    // Durasi dimepetkan tepat di atas seekbar (padding bottom 2.dp) dan fade-out duluan saat pil merah mau pop-up
    AnimatedVisibility(
      visible = showDuration,
      enter = fadeIn(tween(180, easing = YoutubeDecelerateEasing)),
      exit = fadeOut(tween(180, easing = YoutubeAccelerateEasing)),
    ) {
      Box(
        modifier = Modifier
          .padding(bottom = 2.dp)
          .height(26.dp)
          .clip(CircleShape)
          .background(CapsuleDarkBg)
          .clickable(onClick = onToggleInvertDuration)
          .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "$leftTimeText / ${Utils.prettyTime(safeDuration.roundToInt())}",
          color = Color.White,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }

    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    val isCapsuleOpen = activeAction != StickyPillAction.NONE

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

      // 3. Dot merah bulat utuh (13dp) & Pil merah yang menelannya dengan jangkar tengah simetris (center-anchored)
      if (pillWidthDp > 0.dp && pillHeightDp > 0.dp) {
        val anchorX = trackWidthPx * progress
        val centeredOffsetX = (anchorX - (pillWidthPx / 2f)).roundToInt()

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

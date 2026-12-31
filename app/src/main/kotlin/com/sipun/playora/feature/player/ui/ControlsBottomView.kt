package com.sipun.playora.feature.player.ui.controls

import android.content.res.Configuration
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util.getStringForTime
import androidx.media3.ui.compose.state.ProgressStateWithTickInterval
import com.sipun.playora.R
import com.sipun.playora.core.model.VideoContentScale
import com.sipun.playora.core.ui.extensions.copy
import com.sipun.playora.core.ui.theme.LocalGlassBackdrop
import com.sipun.playora.core.ui.theme.LocalLiquidGlassEnabled
import com.sipun.playora.core.ui.theme.appGlassContainer
import com.sipun.playora.feature.player.buttons.NextButton
import com.sipun.playora.feature.player.buttons.PlayPauseButton
import com.sipun.playora.feature.player.buttons.PlayerButton
import com.sipun.playora.feature.player.buttons.PlayerButtonBlackAlpha
import com.sipun.playora.feature.player.buttons.PreviousButton
import com.sipun.playora.feature.player.extensions.imageVector
import com.sipun.playora.feature.player.state.ChaptersState

private const val MILLISECONDS_PER_SECOND = 1_000L

@OptIn(UnstableApi::class)
@Composable
fun ControlsBottomView(
    modifier: Modifier = Modifier,
    player: Player?,
    progressState: ProgressStateWithTickInterval,
    chaptersState: ChaptersState,
    seekPreviewPosition: Long?,
    videoContentScale: VideoContentScale,
    isPipSupported: Boolean,
    showRemainingTime: Boolean,
    onToggleTimeDisplay: () -> Unit,
    onChaptersClick: () -> Unit = {},
    onVideoContentScaleClick: () -> Unit,
    onVideoContentScaleLongClick: () -> Unit,
    onLockControlsClick: () -> Unit,
    onPictureInPictureClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekEnd: () -> Unit,
) {
    val systemBarsPadding = WindowInsets.systemBars.union(
        WindowInsets.displayCutout,
    ).asPaddingValues()
    val useGlass = LocalLiquidGlassEnabled.current && LocalGlassBackdrop.current != null

    val timeTextPositionMs by remember(progressState, seekPreviewPosition) {
        derivedStateOf {
            val position = seekPreviewPosition ?: progressState.currentPositionMs
            val wholeSeconds = position / MILLISECONDS_PER_SECOND
            wholeSeconds * MILLISECONDS_PER_SECOND
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = if (useGlass) 0.28f else 0.45f),
                        Color.Black.copy(alpha = if (useGlass) 0.58f else 0.8f),
                    ),
                ),
            )
            .padding(systemBarsPadding.copy(top = 0.dp))
            .padding(horizontal = 24.dp)
            .padding(top = 16.dp)
            .padding(
                bottom = 16.dp.takeIf { systemBarsPadding.calculateBottomPadding() == 0.dp }
                    ?: 0.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = getStringForTime(timeTextPositionMs),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier.padding(end = 8.dp),
            )

            Box(modifier = Modifier.weight(1f)) {
                PlayerSeekbar(
                    position = (seekPreviewPosition ?: progressState.currentPositionMs).toFloat(),
                    duration = progressState.durationMs.toFloat(),
                    chapters = chaptersState.chapters,
                    onSeek = { onSeek(it.toLong()) },
                    onSeekFinished = { onSeekEnd() },
                )
            }

            Text(
                text = buildString {
                    if (showRemainingTime && progressState.durationMs != C.TIME_UNSET) {
                        val remainingMs = progressState.durationMs - timeTextPositionMs
                        append("-")
                        append(getStringForTime(remainingMs.coerceAtLeast(0)))
                    } else {
                        append(getStringForTime(progressState.durationMs))
                    }
                },
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier
                    .clickable { onToggleTimeDisplay() }
                    .padding(start = 8.dp),
            )
        }

        val configuration = LocalConfiguration.current
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
        ) {
            val hasChapters = chaptersState.chapters.isNotEmpty()
            val useCompactRow = maxWidth < 460.dp || (!isLandscape && hasChapters)
            val iconBtnSize = if (useCompactRow && hasChapters) 36.dp else 40.dp
            val transportSmallSize = when {
                isLandscape -> 48.dp
                useCompactRow && hasChapters -> 36.dp
                else -> 40.dp
            }
            val transportPlaySize = when {
                isLandscape -> 56.dp
                useCompactRow && hasChapters -> 44.dp
                else -> 48.dp
            }
            val iconGlyphSize = if (useCompactRow && hasChapters) 18.dp else 20.dp
            val lockButton: @Composable (Modifier) -> Unit = { buttonModifier ->
                PlayerButton(
                    modifier = buttonModifier.size(iconBtnSize),
                    onClick = onLockControlsClick,
                    containerColor = PlayerButtonBlackAlpha,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = stringResource(R.string.lock_controls),
                        modifier = Modifier.size(iconGlyphSize),
                    )
                }
            }
            val transportControls: @Composable (Modifier) -> Unit = { rowModifier ->
                Row(
                    modifier = rowModifier.appGlassContainer(enabled = useGlass),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        when {
                            useCompactRow -> 4.dp
                            isLandscape -> 24.dp
                            else -> 10.dp
                        },
                    ),
                ) {
                    PreviousButton(
                        modifier = Modifier.size(transportSmallSize),
                        player = player,
                        iconSize = if (isLandscape) 28.dp else 22.dp,
                    )
                    PlayPauseButton(
                        modifier = Modifier.size(transportPlaySize),
                        player = player,
                        iconSize = if (isLandscape) 36.dp else 28.dp,
                    )
                    NextButton(
                        modifier = Modifier.size(transportSmallSize),
                        player = player,
                        iconSize = if (isLandscape) 28.dp else 22.dp,
                    )
                }
            }
            val rightControls: @Composable (Modifier) -> Unit = { rowModifier ->
                Row(
                    modifier = rowModifier.appGlassContainer(enabled = useGlass),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        when {
                            useCompactRow -> 4.dp
                            isLandscape -> 12.dp
                            else -> 16.dp
                        },
                    ),
                ) {
                    if (hasChapters) {
                        PlayerButton(
                            modifier = Modifier.size(iconBtnSize),
                            onClick = onChaptersClick,
                            containerColor = PlayerButtonBlackAlpha,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmarks,
                                contentDescription = stringResource(R.string.chapters),
                                modifier = Modifier.size(iconGlyphSize),
                            )
                        }
                    }
                    PlayerButton(
                        modifier = Modifier.size(iconBtnSize),
                        onClick = onVideoContentScaleClick,
                        onLongClick = onVideoContentScaleLongClick,
                        containerColor = PlayerButtonBlackAlpha,
                    ) {
                        Icon(
                            imageVector = videoContentScale.imageVector(),
                            contentDescription = stringResource(R.string.video_zoom),
                            modifier = Modifier.size(iconGlyphSize),
                        )
                    }
                    if (isPipSupported) {
                        PlayerButton(
                            modifier = Modifier.size(iconBtnSize),
                            onClick = onPictureInPictureClick,
                            containerColor = PlayerButtonBlackAlpha,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureInPictureAlt,
                                contentDescription = stringResource(R.string.pip_settings),
                                modifier = Modifier.size(iconGlyphSize),
                            )
                        }
                    }
                }
            }

            if (useCompactRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    lockButton(Modifier)
                    transportControls(Modifier)
                    rightControls(Modifier)
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    lockButton(Modifier.align(Alignment.CenterStart))
                    transportControls(Modifier.align(Alignment.Center))
                    rightControls(Modifier.align(Alignment.CenterEnd))
                }
            }
        }
    }
}

package com.sipun.playora.feature.player.ui

import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.PlaybackException
import com.sipun.playora.core.ui.components.AppDialog
import com.sipun.playora.core.ui.theme.ConcentricGlassPill
import com.sipun.playora.core.ui.theme.ConcentricPillStyle
import com.sipun.playora.feature.player.model.DecoderRecoveryState
import com.sipun.playora.feature.player.model.DecoderRecoveryStatus
import com.sipun.playora.feature.player.model.DecoderTrackType
import com.sipun.playora.feature.player.model.labelRes
import com.sipun.playora.R as coreUiR

@Composable
internal fun PlayerErrorDialogs(
    decoderRecoveryState: DecoderRecoveryState,
    playbackError: PlaybackException?,
    hasNextMediaItem: Boolean,
    onTryDecoderFallback: () -> Unit,
    onPlayNextVideo: () -> Unit,
    onExit: () -> Unit,
) {
    val unsupportedMode = decoderRecoveryState.unsupportedMode
    val recoveryTrackType = decoderRecoveryState.trackType
    if (
        decoderRecoveryState.status == DecoderRecoveryStatus.AWAITING_CONFIRMATION &&
        unsupportedMode != null &&
        recoveryTrackType != null
    ) {
        AppDialog(
            onDismissRequest = {
                if (recoveryTrackType == DecoderTrackType.VIDEO) onTryDecoderFallback()
            },
            title = { Text(text = stringResource(coreUiR.string.decoder)) },
            content = {
                Text(
                    text = stringResource(
                        id = when (recoveryTrackType) {
                            DecoderTrackType.VIDEO ->
                                coreUiR.string.video_decoder_mode_not_supported

                            DecoderTrackType.AUDIO ->
                                coreUiR.string.audio_decoder_mode_not_supported
                        },
                        stringResource(unsupportedMode.labelRes),
                    ),
                )
            },
            confirmButton = {
                ConcentricGlassPill(
                    onClick = onTryDecoderFallback,
                    fillWidth = false,
                    outerRadius = 22.dp,
                    style = ConcentricPillStyle.PRIMARY,
                    modifier = Modifier.height(44.dp),
                ) {
                    Text(
                        text = stringResource(coreUiR.string.okay),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
        )
    }

    val allDecoderModesFailed = decoderRecoveryState.status == DecoderRecoveryStatus.FAILED
    val showPlayerError = allDecoderModesFailed ||
            (
                    decoderRecoveryState.status == DecoderRecoveryStatus.NONE &&
                            playbackError != null
                    )
    if (showPlayerError) {
        AppDialog(
            onDismissRequest = {},
            title = { Text(text = stringResource(coreUiR.string.error_playing_video)) },
            content = {
                Text(
                    text = playbackError?.message
                        ?: stringResource(
                            id = if (allDecoderModesFailed) {
                                coreUiR.string.no_supported_decoder
                            } else {
                                coreUiR.string.unknown_error
                            },
                        ),
                )
            },
            confirmButton = {
                if (hasNextMediaItem) {
                    ConcentricGlassPill(
                        onClick = onPlayNextVideo,
                        fillWidth = false,
                        outerRadius = 22.dp,
                        style = ConcentricPillStyle.PRIMARY,
                        modifier = Modifier.height(44.dp),
                    ) {
                        Text(
                            text = stringResource(coreUiR.string.play_next_video),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            },
            dismissButton = {
                ConcentricGlassPill(
                    onClick = onExit,
                    fillWidth = false,
                    outerRadius = 22.dp,
                    style = ConcentricPillStyle.NEUTRAL,
                    modifier = Modifier.height(44.dp),
                ) {
                    Text(
                        text = stringResource(coreUiR.string.exit),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
        )
    }
}

package com.sipun.playora.feature.videopicker.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sipun.playora.R
import com.sipun.playora.core.common.Utils
import com.sipun.playora.core.model.MediaInfo
import com.sipun.playora.core.ui.components.AppDialog

@Composable
fun MediaInfoDialog(mediaInfo: MediaInfo, onDismiss: () -> Unit) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = mediaInfo.video.displayName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        content = {
            HorizontalDivider()
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                item {
                    MediaInfoTitle(text = stringResource(R.string.file))
                    MediaInfoText(
                        title = stringResource(id = R.string.file),
                        subText = mediaInfo.video.nameWithExtension,
                    )
                    MediaInfoText(
                        title = stringResource(id = R.string.location),
                        subText = mediaInfo.video.parentPath,
                    )
                    MediaInfoText(
                        title = stringResource(id = R.string.size),
                        subText = mediaInfo.video.formattedFileSize,
                    )
                    MediaInfoText(
                        title = stringResource(id = R.string.duration),
                        subText = mediaInfo.video.formattedDuration,
                    )
                    mediaInfo.video.format?.let {
                        MediaInfoText(
                            title = stringResource(id = R.string.format),
                            subText = it,
                        )
                    }
                    mediaInfo.videoStream?.let { videoStream ->
                        MediaInfoTitle(text = stringResource(id = R.string.video_track))
                        videoStream.title?.let {
                            MediaInfoText(
                                title = stringResource(id = R.string.title),
                                subText = it,
                            )
                        }
                        MediaInfoText(
                            title = stringResource(id = R.string.codec),
                            subText = videoStream.codecName,
                        )
                        MediaInfoText(
                            title = stringResource(id = R.string.resolution),
                            subText = "${videoStream.frameWidth} x ${videoStream.frameHeight}",
                        )
                        MediaInfoText(
                            title = stringResource(id = R.string.frame_rate),
                            subText = videoStream.frameRate.toInt().toString(),
                        )
                        Utils.formatBitrate(videoStream.bitRate)?.let {
                            MediaInfoText(
                                title = stringResource(id = R.string.bitrate),
                                subText = it,
                            )
                        }
                    }
                }
                itemsIndexed(mediaInfo.audioStreams) { index, audioStream ->
                    MediaInfoTitle(
                        text = "${stringResource(id = R.string.audio_track)} #${index + 1}",
                    )
                    audioStream.title?.let {
                        MediaInfoText(
                            title = stringResource(id = R.string.title),
                            subText = it,
                        )
                    }
                    MediaInfoText(
                        title = stringResource(id = R.string.codec),
                        subText = audioStream.codecName,
                    )
                    MediaInfoText(
                        title = stringResource(id = R.string.sample_rate),
                        subText = "${audioStream.sampleRate} Hz",
                    )
                    MediaInfoText(
                        title = stringResource(id = R.string.sample_format),
                        subText = audioStream.sampleFormat.toString(),
                    )
                    Utils.formatBitrate(audioStream.bitRate)?.let {
                        MediaInfoText(
                            title = stringResource(id = R.string.bitrate),
                            subText = it,
                        )
                    }
                    MediaInfoText(
                        title = stringResource(id = R.string.channels),
                        subText = audioStream.channelLayout ?: audioStream.channels.toString(),
                    )
                    Utils.formatLanguage(audioStream.language)?.let {
                        MediaInfoText(
                            title = stringResource(id = R.string.language),
                            subText = it,
                        )
                    }
                }
                itemsIndexed(mediaInfo.subtitleStreams) { index, subtitleStream ->
                    MediaInfoTitle(
                        text = "${stringResource(id = R.string.subtitle_track)} #${index + 1}",
                    )
                    subtitleStream.title?.let {
                        MediaInfoText(
                            title = stringResource(id = R.string.title),
                            subText = it,
                        )
                    }
                    MediaInfoText(
                        title = stringResource(id = R.string.codec),
                        subText = subtitleStream.codecName,
                    )
                    Utils.formatLanguage(subtitleStream.language)?.let {
                        MediaInfoText(
                            title = stringResource(id = R.string.language),
                            subText = it,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(id = R.string.okay)) }
        },
    )
}

@Composable
private fun MediaInfoTitle(
    text: String,
    paddingValues: PaddingValues = PaddingValues(
        top = 16.dp,
        bottom = 2.dp,
    ),
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(paddingValues = paddingValues),
    )
}

@Composable
private fun MediaInfoText(title: String, subText: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        Text(
            text = "$title: ",
            style = MaterialTheme.typography.titleSmall,
        )
        Text(text = subText)
    }
}

package com.sipun.playora.feature.videopicker.composables

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.sipun.playora.R
import com.sipun.playora.core.common.Utils
import com.sipun.playora.core.model.Folder
import com.sipun.playora.core.model.MediaInfo
import com.sipun.playora.core.ui.components.AppDialog
import com.sipun.playora.core.ui.designsystem.AppIcons
import com.sipun.playora.core.ui.theme.isAppGlassActive
import java.text.DateFormat
import java.util.Date

@Composable
fun MediaInfoDialog(mediaInfo: MediaInfo, onDismiss: () -> Unit) {
    val glassActive = isAppGlassActive()
    val fullPath = "${mediaInfo.video.parentPath.trimEnd('/')}/${mediaInfo.video.nameWithExtension}"
    val resolutionBadge = mediaInfo.videoStream?.let { stream ->
        minOf(stream.frameWidth, stream.frameHeight).takeIf { it > 0 }?.let { "${it}p" }
    }
    val fpsBadge = mediaInfo.videoStream?.frameRate?.toInt()?.takeIf { it > 0 }?.let { "$it fps" }
    val codecBadge = mediaInfo.videoStream?.codecName?.substringBefore(" /")?.trim()?.takeIf { it.isNotEmpty() }

    AppDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = mediaInfo.video.nameWithExtension,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    resolutionBadge?.let { SpecPill(it) }
                    fpsBadge?.let { SpecPill(it) }
                    codecBadge?.let { SpecPill(it) }
                    SpecPill(mediaInfo.video.formattedFileSize)
                    SpecPill(mediaInfo.video.formattedDuration)
                }
            }
        },
        content = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    MediaInfoCard(
                        icon = AppIcons.Folder,
                        title = stringResource(R.string.file),
                        glassActive = glassActive,
                        trailing = { CopyPathButton(fullPath) },
                    ) {
                        MediaInfoRow(
                            label = stringResource(R.string.location),
                            value = mediaInfo.video.parentPath,
                        )
                        MediaInfoRow(
                            label = stringResource(R.string.size),
                            value = mediaInfo.video.formattedFileSize,
                        )
                        MediaInfoRow(
                            label = stringResource(R.string.duration),
                            value = mediaInfo.video.formattedDuration,
                        )
                        mediaInfo.video.format?.let {
                            MediaInfoRow(
                                label = stringResource(R.string.format),
                                value = it,
                            )
                        }
                    }
                }

                mediaInfo.videoStream?.let { videoStream ->
                    item {
                        MediaInfoCard(
                            icon = AppIcons.Movie,
                            title = stringResource(R.string.video_track),
                            glassActive = glassActive,
                        ) {
                            videoStream.title?.let {
                                MediaInfoRow(
                                    label = stringResource(R.string.title),
                                    value = it,
                                )
                            }
                            MediaInfoRow(
                                label = stringResource(R.string.codec),
                                value = videoStream.codecName,
                            )
                            MediaInfoRow(
                                label = stringResource(R.string.resolution),
                                value = "${videoStream.frameWidth} × ${videoStream.frameHeight}",
                            )
                            MediaInfoRow(
                                label = stringResource(R.string.frame_rate),
                                value = "${videoStream.frameRate.toInt()} fps",
                            )
                            Utils.formatBitrate(videoStream.bitRate)?.let {
                                MediaInfoRow(
                                    label = stringResource(R.string.bitrate),
                                    value = it,
                                )
                            }
                        }
                    }
                }

                itemsIndexed(mediaInfo.audioStreams) { index, audioStream ->
                    val language = Utils.formatLanguage(audioStream.language)
                    val header = buildString {
                        append("${stringResource(R.string.audio_track)} #${index + 1}")
                        if (!language.isNullOrBlank()) append(" · $language")
                    }
                    MediaInfoCard(
                        icon = AppIcons.Headset,
                        title = header,
                        glassActive = glassActive,
                    ) {
                        audioStream.title?.let {
                            MediaInfoRow(
                                label = stringResource(R.string.title),
                                value = it,
                            )
                        }
                        MediaInfoRow(
                            label = stringResource(R.string.codec),
                            value = audioStream.codecName,
                        )
                        MediaInfoRow(
                            label = stringResource(R.string.channels),
                            value = audioStream.channelLayout ?: audioStream.channels.toString(),
                        )
                        Utils.formatBitrate(audioStream.bitRate)?.let {
                            MediaInfoRow(
                                label = stringResource(R.string.bitrate),
                                value = it,
                            )
                        }
                        MediaInfoRow(
                            label = stringResource(R.string.sample_rate),
                            value = "${audioStream.sampleRate} Hz",
                        )
                        MediaInfoRow(
                            label = stringResource(R.string.sample_format),
                            value = audioStream.sampleFormat.toString(),
                        )
                    }
                }

                itemsIndexed(mediaInfo.subtitleStreams) { index, subtitleStream ->
                    val language = Utils.formatLanguage(subtitleStream.language)
                    val header = buildString {
                        append("${stringResource(R.string.subtitle_track)} #${index + 1}")
                        if (!language.isNullOrBlank()) append(" · $language")
                    }
                    MediaInfoCard(
                        icon = AppIcons.Subtitle,
                        title = header,
                        glassActive = glassActive,
                    ) {
                        subtitleStream.title?.let {
                            MediaInfoRow(
                                label = stringResource(R.string.title),
                                value = it,
                            )
                        }
                        MediaInfoRow(
                            label = stringResource(R.string.codec),
                            value = subtitleStream.codecName,
                        )
                    }
                }
            }
        },
        confirmButton = { OkayPillButton(onDismiss) },
    )
}

@Composable
fun FolderInfoDialog(folder: Folder, onDismiss: () -> Unit) {
    val sizeText = Utils.formatFileSize(folder.totalSize)
    val durationText = folder.totalDuration.takeIf { it > 0L }?.let(Utils::formatDurationMillis)
    val videosText = if (folder.videosCount == 1) "1 video" else "${folder.videosCount} videos"

    AppDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SpecPill(videosText)
                    if (folder.foldersCount > 0) {
                        SpecPill(if (folder.foldersCount == 1) "1 folder" else "${folder.foldersCount} folders")
                    }
                    SpecPill(sizeText)
                    durationText?.let { SpecPill(it) }
                }
            }
        },
        content = {
            MediaInfoCard(
                icon = AppIcons.Folder,
                title = stringResource(R.string.info),
                glassActive = isAppGlassActive(),
                trailing = { CopyPathButton(folder.path) },
            ) {
                MediaInfoRow(stringResource(R.string.location), folder.path)
                MediaInfoRow(stringResource(R.string.size), sizeText)
                durationText?.let { MediaInfoRow(stringResource(R.string.duration), it) }
                MediaInfoRow("Videos", folder.videosCount.toString())
                if (folder.foldersCount > 0) MediaInfoRow("Subfolders", folder.foldersCount.toString())
                if (folder.dateModified > 0L) {
                    MediaInfoRow(
                        "Modified",
                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(Date(folder.dateModified * 1000L)),
                    )
                }
            }
        },
        confirmButton = { OkayPillButton(onDismiss) },
    )
}

@Composable
private fun CopyPathButton(path: String) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable {
                scope.launch {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("path", path)))
                }
            }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "Copy path",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun OkayPillButton(onClick: () -> Unit) {
    Text(
        text = stringResource(R.string.okay),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f), CircleShape)
            .border(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
    )
}

@Composable
private fun MediaInfoCard(
    icon: ImageVector,
    title: String,
    glassActive: Boolean,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val bgColor = if (glassActive) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val borderColor = if (glassActive) {
        Color.White.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor, shape)
            .border(0.75.dp, borderColor, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            trailing?.invoke()
        }
        content()
    }
}

@Composable
private fun SpecPill(text: String) {
    val shape = CircleShape
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), shape)
            .border(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun MediaInfoRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

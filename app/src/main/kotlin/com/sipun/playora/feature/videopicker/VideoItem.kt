package com.sipun.playora.feature.videopicker.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.sipun.playora.R
import com.sipun.playora.core.media.SubtitleTracker
import com.sipun.playora.core.model.ApplicationPreferences
import com.sipun.playora.core.model.MediaLayoutMode
import com.sipun.playora.core.model.Video
import com.sipun.playora.core.model.isNew
import com.sipun.playora.core.ui.components.AppSegmentedListItem
import com.sipun.playora.core.ui.components.DestructiveRed
import com.sipun.playora.core.ui.designsystem.AppIcons

@Composable
fun VideoItem(
    video: Video,
    isRecentlyPlayedVideo: Boolean,
    preferences: ApplicationPreferences,
    modifier: Modifier = Modifier,
    isFirstItem: Boolean = false,
    isLastItem: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onRenameClick: (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    onHideClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
) {
    when (preferences.mediaLayoutMode) {
        MediaLayoutMode.LIST -> VideoListItem(
            video = video,
            isRecentlyPlayedVideo = isRecentlyPlayedVideo,
            preferences = preferences,
            modifier = modifier,
            isFirstItem = isFirstItem,
            isLastItem = isLastItem,
            selected = selected,
            onClick = onClick,
            onLongClick = onLongClick,
            onRenameClick = onRenameClick,
            onInfoClick = onInfoClick,
            onHideClick = onHideClick,
            onDeleteClick = onDeleteClick,
        )

        MediaLayoutMode.GRID -> VideoGridItem(
            video = video,
            isRecentlyPlayedVideo = isRecentlyPlayedVideo,
            preferences = preferences,
            modifier = modifier,
            isFirstItem = isFirstItem,
            isLastItem = isLastItem,
            selected = selected,
            onClick = onClick,
            onLongClick = onLongClick,
            onRenameClick = onRenameClick,
            onInfoClick = onInfoClick,
            onHideClick = onHideClick,
            onDeleteClick = onDeleteClick,
        )
    }
}

@Composable
fun VideoListItem(
    video: Video,
    isRecentlyPlayedVideo: Boolean,
    preferences: ApplicationPreferences,
    modifier: Modifier = Modifier,
    isFirstItem: Boolean = false,
    isLastItem: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onRenameClick: (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    onHideClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
) {
    val path = video.path.substringBeforeLast(delimiter = "/")
    val context = LocalContext.current
    val hasSubtitles by produceState(
        initialValue = video.subtitleStreams.isNotEmpty(),
        key1 = video.uriString,
        key2 = video.dateModified,
    ) {
        if (!value) {
            value = SubtitleTracker.hasSubtitles(context, video)
        }
    }
    val showPath = preferences.showPathField && path.isNotBlank()
    val showSize =
        preferences.showSizeField && video.size > 0 && video.formattedFileSize.isNotBlank()
    val showResolution = preferences.showResolutionField && video.height > 0
    val hasOverflowMenu = !selected &&
        (onRenameClick != null || onInfoClick != null || onHideClick != null || onDeleteClick != null)

    AppSegmentedListItem(
        modifier = modifier,
        selected = selected,
        contentPadding = PaddingValues(8.dp),
        colors = ListItemDefaults.segmentedColors(
            containerColor = Color.Transparent,
            contentColor = if (isRecentlyPlayedVideo && preferences.markLastPlayedMedia) {
                MaterialTheme.colorScheme.primary
            } else {
                ListItemDefaults.segmentedColors().contentColor
            },
            supportingContentColor = if (isRecentlyPlayedVideo && preferences.markLastPlayedMedia) {
                MaterialTheme.colorScheme.primary
            } else {
                ListItemDefaults.colors().supportingContentColor
            },
            selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f),
        ),
        isFirstItem = isFirstItem,
        isLastItem = isLastItem,
        onClick = onClick,
        onLongClick = onLongClick,
        leadingContent = {
            ThumbnailView(
                video = video,
                preferences = preferences,
                modifier = Modifier
                    .width(
                        width = min(
                            128.dp,
                            b =
                                LocalConfiguration.current.screenWidthDp.dp * 0.30f,
                        ),
                    ),
            )
        },
        trailingContent = if (hasOverflowMenu) {
            {
                VideoOverflowMenu(
                    onRenameClick = onRenameClick,
                    onInfoClick = onInfoClick,
                    onHideClick = onHideClick,
                    onDeleteClick = onDeleteClick,
                )
            }
        } else {
            null
        },
        content = {
            Text(
                text = if (preferences.showExtensionField) {
                    video.nameWithExtension
                } else {
                    video.displayName
                },
                maxLines = 2,
                style = MaterialTheme.typography.titleMedium.copy(lineBreak = LineBreak.Heading),
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = if (showPath || showSize || showResolution || hasSubtitles) {
            {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (showPath) {
                        Text(
                            text = path,
                            maxLines = 2,
                            style = MaterialTheme.typography.bodySmall,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (showSize || showResolution || hasSubtitles) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (showSize) {
                                InfoChip(text = video.formattedFileSize)
                            }
                            if (showResolution) {
                                InfoChip(text = "${video.height}p")
                            }
                            if (hasSubtitles) {
                                InfoChip(
                                    text = "CC",
                                    backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            null
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VideoGridItem(
    modifier: Modifier = Modifier,
    video: Video,
    isRecentlyPlayedVideo: Boolean,
    preferences: ApplicationPreferences,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 13.sp,
        lineHeight = 17.sp,
    ),
    isFirstItem: Boolean = false,
    isLastItem: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onRenameClick: (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    onHideClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val hasSubtitles by produceState(
        initialValue = video.subtitleStreams.isNotEmpty(),
        key1 = video.uriString,
        key2 = video.dateModified,
    ) {
        if (!value) {
            value = SubtitleTracker.hasSubtitles(context, video)
        }
    }
    val hasOverflowMenu = !selected &&
        (onRenameClick != null || onInfoClick != null || onHideClick != null || onDeleteClick != null)

    AppSegmentedListItem(
        modifier = modifier.fillMaxWidth(),
        selected = selected,
        contentPadding = PaddingValues(6.dp),
        colors = ListItemDefaults.segmentedColors(
            containerColor = Color.Transparent,
            contentColor = if (isRecentlyPlayedVideo && preferences.markLastPlayedMedia) {
                MaterialTheme.colorScheme.primary
            } else {
                ListItemDefaults.segmentedColors().contentColor
            },
            supportingContentColor = if (isRecentlyPlayedVideo && preferences.markLastPlayedMedia) {
                MaterialTheme.colorScheme.primary
            } else {
                ListItemDefaults.colors().supportingContentColor
            },
            selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f),
        ),
        isFirstItem = isFirstItem,
        isLastItem = isLastItem,
        onClick = onClick,
        onLongClick = onLongClick,
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ThumbnailView(
                    video = video,
                    preferences = preferences,
                    showSubtitleBadge = hasSubtitles,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = if (preferences.showExtensionField) {
                            video.nameWithExtension
                        } else {
                            video.displayName
                        },
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        style = textStyle.copy(lineBreak = LineBreak.Simple),
                        overflow = TextOverflow.Ellipsis,
                        textAlign = if (hasOverflowMenu) TextAlign.Start else TextAlign.Center,
                        color = if (isRecentlyPlayedVideo && preferences.markLastPlayedMedia) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            ListItemDefaults.colors().contentColor
                        },
                    )
                    if (hasOverflowMenu) {
                        VideoOverflowMenu(
                            compact = true,
                            onRenameClick = onRenameClick,
                            onInfoClick = onInfoClick,
                            onHideClick = onHideClick,
                            onDeleteClick = onDeleteClick,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun VideoOverflowMenu(
    compact: Boolean = false,
    onRenameClick: (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    onHideClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = if (compact) Modifier.size(28.dp) else Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = AppIcons.MoreVert,
                contentDescription = stringResource(R.string.more_options),
                modifier = Modifier.size(if (compact) 18.dp else 20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            onRenameClick?.let { onClick ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.rename)) },
                    leadingIcon = {
                        Icon(imageVector = AppIcons.Edit, contentDescription = null)
                    },
                    onClick = {
                        expanded = false
                        onClick()
                    },
                )
            }
            onInfoClick?.let { onClick ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.info)) },
                    leadingIcon = {
                        Icon(imageVector = AppIcons.Info, contentDescription = null)
                    },
                    onClick = {
                        expanded = false
                        onClick()
                    },
                )
            }
            onHideClick?.let { onClick ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.hide)) },
                    leadingIcon = {
                        Icon(imageVector = AppIcons.HideSource, contentDescription = null)
                    },
                    onClick = {
                        expanded = false
                        onClick()
                    },
                )
            }
            onDeleteClick?.let { onClick ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.delete),
                            color = DestructiveRed,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = AppIcons.Delete,
                            contentDescription = null,
                            tint = DestructiveRed,
                        )
                    },
                    onClick = {
                        expanded = false
                        onClick()
                    },
                )
            }
        }
    }
}

private fun Video.isLocalUri(): Boolean {
    val scheme = uriString.toUri().scheme
    return scheme.equals(
        other = "content",
        ignoreCase = true,
    ) ||
            scheme.equals(
                other = "file",
                ignoreCase = true,
            )
}

@Composable
private fun ThumbnailView(
    modifier: Modifier = Modifier,
    video: Video,
    preferences: ApplicationPreferences,
    showSubtitleBadge: Boolean = false,
) {
    val context = LocalContext.current
    val isLocalVideo = remember(video.uriString) { video.isLocalUri() }
    val isNew = video.isNew()
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
            .aspectRatio(ratio = 16f / 10f),
    ) {
        Icon(
            imageVector = AppIcons.Video,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.surfaceColorAtElevation(100.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize(fraction = 0.5f),
        )
        if (preferences.showThumbnailField && isLocalVideo) {
            AsyncImage(
                model = ImageRequest.Builder(context = context)
                    .data(video.uriString)
                    .crossfade(enable = true)
                    .build(),
                contentDescription = null,
                alignment = Alignment.Center,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (preferences.showDurationField && video.duration > 0 &&
            video.formattedDuration.isNotBlank()
        ) {
            InfoChip(
                text = video.formattedDuration,
                modifier = Modifier
                    .padding(5.dp)
                    .align(Alignment.BottomEnd),
                backgroundColor = Color.Black.copy(alpha = 0.6f),
                contentColor = Color.White,
                shape = MaterialTheme.shapes.extraSmall,
            )
        }

        if (isNew) {
            InfoChip(
                text = stringResource(R.string.new_label),
                modifier = Modifier
                    .padding(5.dp)
                    .align(Alignment.TopStart),
                backgroundColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = MaterialTheme.shapes.extraSmall,
            )
        }

        if (showSubtitleBadge) {
            InfoChip(
                text = "CC",
                modifier = Modifier
                    .padding(5.dp)
                    .align(Alignment.TopEnd),
                backgroundColor = Color.Black.copy(alpha = 0.6f),
                contentColor = Color.White,
                shape = MaterialTheme.shapes.extraSmall,
            )
        }

        if (preferences.showPlayedProgress && video.playedPercentage != null) {
            Box(
                modifier = Modifier
                    .height(4.dp)
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = video.playedPercentage)
                        .fillMaxHeight()
                        .clip(shape = CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}


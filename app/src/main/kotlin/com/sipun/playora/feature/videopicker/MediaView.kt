package com.sipun.playora.feature.videopicker.composables

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.sipun.playora.R
import com.sipun.playora.core.domain.MediaHolder
import com.sipun.playora.core.model.ApplicationPreferences
import com.sipun.playora.core.model.Folder
import com.sipun.playora.core.model.MediaLayoutMode
import com.sipun.playora.core.model.MediaViewMode
import com.sipun.playora.core.model.Video
import com.sipun.playora.core.ui.components.ListSectionTitle
import com.sipun.playora.core.ui.extensions.plus
import com.sipun.playora.feature.videopicker.state.SelectionManager
import com.sipun.playora.feature.videopicker.state.rememberSelectionManager
import kotlin.math.abs

@Composable
fun MediaView(
    mediaHolder: MediaHolder,
    recentlyPlayedVideo: Video?,
    recentlyPlayedFolder: Folder?,
    preferences: ApplicationPreferences,
    showHeaders: Boolean = preferences.mediaViewMode == MediaViewMode.FOLDER_TREE,
    contentPadding: PaddingValues = PaddingValues(),
    selectionManager: SelectionManager = rememberSelectionManager(),
    selectionEnabled: Boolean = true,
    lazyGridState: LazyGridState = rememberLazyGridState(),
    modifier: Modifier = Modifier,
    onFolderClick: (String) -> Unit,
    onVideoClick: (Uri) -> Unit,
    onVideoRename: ((Video) -> Unit)? = null,
    onVideoInfo: ((Video) -> Unit)? = null,
    onVideoHide: ((Video) -> Unit)? = null,
    onVideoDelete: ((Video) -> Unit)? = null,
    onFolderHide: ((Folder) -> Unit)? = null,
    onFolderDelete: ((Folder) -> Unit)? = null,
) {
    val haptic = LocalHapticFeedback.current

    val folderMinWidth = 90.dp
    val videoMinWidth = 130.dp

    BoxWithConstraints {
        val contentHorizontalPadding = when (preferences.mediaLayoutMode) {
            MediaLayoutMode.LIST -> 4.dp
            MediaLayoutMode.GRID -> 8.dp
        }
        val itemSpacing = when (preferences.mediaLayoutMode) {
            MediaLayoutMode.LIST -> 0.dp
            MediaLayoutMode.GRID -> 2.dp
        }
        val maxWidth = this.maxWidth - (contentHorizontalPadding * 2) - itemSpacing
        val maxFolders = (maxWidth / folderMinWidth).toInt().coerceAtLeast(minimumValue = 1)
        val maxVideos = (maxWidth / videoMinWidth).toInt().coerceAtLeast(minimumValue = 1)
        val maxListColumns = (maxWidth / 320.dp).toInt().coerceIn(
            minimumValue = 1,
            maximumValue = 3,
        )
        val spans = when (preferences.mediaLayoutMode) {
            MediaLayoutMode.LIST -> maxListColumns

            MediaLayoutMode.GRID -> lcm(
                a = maxFolders,
                b = maxVideos,
            )
        }

        val singleFolderSpan = when (preferences.mediaLayoutMode) {
            MediaLayoutMode.LIST -> 1
            MediaLayoutMode.GRID -> spans / maxFolders
        }
        val singleVideoSpan = when (preferences.mediaLayoutMode) {
            MediaLayoutMode.LIST -> 1
            MediaLayoutMode.GRID -> spans / maxVideos
        }
        val horizontalItemSpacing = if (
            preferences.mediaLayoutMode == MediaLayoutMode.LIST && maxListColumns > 1
        ) {
            8.dp
        } else {
            itemSpacing
        }

        LazyVerticalGrid(
            modifier = modifier.fillMaxSize(),
            state = lazyGridState,
            columns = GridCells.Fixed(count = spans),
            contentPadding =
                contentPadding +
                        PaddingValues(
                            horizontal = contentHorizontalPadding,
                            vertical = 8.dp,
                        ),
            verticalArrangement = Arrangement.spacedBy(space = itemSpacing),
            horizontalArrangement = Arrangement.spacedBy(space = horizontalItemSpacing),
        ) {
            if (showHeaders && mediaHolder.folders.isNotEmpty()) {
                item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                    ListSectionTitle(
                        text =
                            stringResource(
                                id = R.string.folders,
                            ) + " (${mediaHolder.folders.size})",
                    )
                }
            }
            itemsIndexed(
                items = mediaHolder.folders,
                key = { _, folder -> folder.path },
                span = { _, _ -> GridItemSpan(currentLineSpan = singleFolderSpan) },
            ) { index, folder ->
                val selected by remember {
                    derivedStateOf {
                        selectionEnabled && selectionManager.isFolderSelected(folder = folder)
                    }
                }
                FolderItem(
                    folder = folder,
                    isRecentlyPlayedFolder = folder.path == recentlyPlayedFolder?.path,
                    preferences = preferences,
                    selected = selected,
                    isFirstItem = index == 0,
                    isLastItem = index == mediaHolder.folders.lastIndex,
                    onClick = {
                        if (selectionEnabled && selectionManager.isInSelectionMode) {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            selectionManager.toggleFolderSelection(folder = folder)
                        } else {
                            onFolderClick(folder.path)
                        }
                    },
                    onLongClick = if (selectionEnabled) {
                        {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectionManager.toggleFolderSelection(folder = folder)
                        }
                    } else {
                        null
                    },
                    onHideClick = if (!selectionManager.isInSelectionMode && onFolderHide != null) {
                        { onFolderHide(folder) }
                    } else {
                        null
                    },
                    onDeleteClick = if (!selectionManager.isInSelectionMode && onFolderDelete != null) {
                        { onFolderDelete(folder) }
                    } else {
                        null
                    },
                )
            }

            if (preferences.mediaViewMode == MediaViewMode.FOLDER_TREE &&
                mediaHolder.folders.isNotEmpty()
            ) {
                item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                    Spacer(modifier = Modifier.size(8.dp))
                }
            }

            if (showHeaders && mediaHolder.videos.isNotEmpty()) {
                item(span = { GridItemSpan(currentLineSpan = maxLineSpan) }) {
                    ListSectionTitle(
                        text =
                            stringResource(id = R.string.videos) + " (${mediaHolder.videos.size})",
                    )
                }
            }

            itemsIndexed(
                items = mediaHolder.videos,
                key = { _, video -> video.uriString },
                span = { _, _ -> GridItemSpan(currentLineSpan = singleVideoSpan) },
            ) { index, video ->
                val selected by remember {
                    derivedStateOf {
                        selectionEnabled && selectionManager.isVideoSelected(video = video)
                    }
                }
                VideoItem(
                    video = video,
                    preferences = preferences,
                    isRecentlyPlayedVideo = video.path == recentlyPlayedVideo?.path,
                    isFirstItem = index == 0,
                    isLastItem = index == mediaHolder.videos.lastIndex,
                    selected = selected,
                    onClick = {
                        if (selectionEnabled && selectionManager.isInSelectionMode) {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            selectionManager.toggleVideoSelection(video = video)
                        } else {
                            onVideoClick(video.uriString.toUri())
                        }
                    },
                    onLongClick = if (selectionEnabled) {
                        {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectionManager.toggleVideoSelection(video = video)
                        }
                    } else {
                        null
                    },
                    onRenameClick = if (!selectionManager.isInSelectionMode && onVideoRename != null) {
                        { onVideoRename(video) }
                    } else {
                        null
                    },
                    onInfoClick = if (!selectionManager.isInSelectionMode && onVideoInfo != null) {
                        { onVideoInfo(video) }
                    } else {
                        null
                    },
                    onHideClick = if (!selectionManager.isInSelectionMode && onVideoHide != null) {
                        { onVideoHide(video) }
                    } else {
                        null
                    },
                    onDeleteClick = if (!selectionManager.isInSelectionMode && onVideoDelete != null) {
                        { onVideoDelete(video) }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

fun lcm(a: Int, b: Int): Int = abs(n = a * b) / gcd(
    a = a,
    b = b,
)

fun gcd(a: Int, b: Int): Int = if (b == 0) {
    a
} else {
    gcd(
        a = b,
        b = a % b,
    )
}

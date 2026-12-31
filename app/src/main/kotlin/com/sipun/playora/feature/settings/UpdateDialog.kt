package com.sipun.playora.settings

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.playora.R
import com.sipun.playora.core.ui.designsystem.AppIcons
import com.sipun.playora.core.ui.theme.AppGlassModalOverlay
import com.sipun.playora.core.ui.theme.ConcentricGlassPill
import com.sipun.playora.core.ui.theme.ConcentricPillStyle
import com.sipun.playora.core.ui.theme.LocalAccentBrush
import com.sipun.playora.core.ui.theme.isAppGlassActive
import com.sipun.playora.core.ui.theme.rememberGlassInnerBorderColor
import com.sipun.playora.core.ui.theme.rememberGlassInnerContainerColor
import com.sipun.playora.core.update.AppUpdate
import com.sipun.playora.core.update.UpdateManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

sealed interface UpdateFlowState {
    data class Available(val update: AppUpdate) : UpdateFlowState
    data class Downloading(
        val update: AppUpdate,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progressPercent: Int,
    ) : UpdateFlowState

    data class Installing(val update: AppUpdate) : UpdateFlowState
    data class PermissionRequired(val update: AppUpdate, val apk: File) : UpdateFlowState
    data class UpToDate(val version: String) : UpdateFlowState
    data class Error(val message: String, val update: AppUpdate? = null) : UpdateFlowState
}

internal enum class UpdateStep {
    AVAILABLE,
    DOWNLOADING,
    INSTALLING,
    PERMISSION_REQUIRED,
    UP_TO_DATE,
    ERROR,
}

internal val UpdateFlowState.step: UpdateStep
    get() = when (this) {
        is UpdateFlowState.Available -> UpdateStep.AVAILABLE
        is UpdateFlowState.Downloading -> UpdateStep.DOWNLOADING
        is UpdateFlowState.Installing -> UpdateStep.INSTALLING
        is UpdateFlowState.PermissionRequired -> UpdateStep.PERMISSION_REQUIRED
        is UpdateFlowState.UpToDate -> UpdateStep.UP_TO_DATE
        is UpdateFlowState.Error -> UpdateStep.ERROR
    }

@Stable
class UpdateFlowController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val downloadFailedText: String,
) {
    var state by mutableStateOf<UpdateFlowState?>(null)
        private set

    private var downloadJob: Job? = null

    fun show(newState: UpdateFlowState) {
        state = newState
    }

    fun dismiss() {
        downloadJob?.cancel()
        downloadJob = null
        state = null
    }

    fun startDownload(update: AppUpdate) {
        downloadJob?.cancel()
        downloadJob = scope.launch {
            state = UpdateFlowState.Downloading(
                update = update,
                downloadedBytes = 0L,
                totalBytes = update.size,
                progressPercent = 0,
            )
            try {
                val apk = UpdateManager.download(context, update) { downloaded, total ->
                    val percent = if (total > 0) {
                        ((downloaded * 100) / total).toInt().coerceIn(0, 100)
                    } else {
                        0
                    }
                    state = UpdateFlowState.Downloading(
                        update = update,
                        downloadedBytes = downloaded,
                        totalBytes = total,
                        progressPercent = percent,
                    )
                }
                installApk(update, apk)
            } catch (_: CancellationException) {
                state = null
            } catch (error: Exception) {
                state = UpdateFlowState.Error(
                    message = error.message ?: downloadFailedText,
                    update = update,
                )
            }
        }
    }

    fun installApk(update: AppUpdate, apk: File) {
        state = UpdateFlowState.Installing(update)
        state = if (UpdateManager.install(context, apk)) {
            null
        } else {
            UpdateFlowState.PermissionRequired(update = update, apk = apk)
        }
    }
}

@Composable
fun rememberUpdateFlowController(context: Context): UpdateFlowController {
    val scope = rememberCoroutineScope()
    val downloadFailedText = stringResource(R.string.update_download_failed)
    return remember(context, scope, downloadFailedText) {
        UpdateFlowController(
            context = context,
            scope = scope,
            downloadFailedText = downloadFailedText,
        )
    }
}

@Composable
fun UpdateDialogHost(controller: UpdateFlowController) {
    val currentState = controller.state ?: return
    UpdateDialog(
        state = currentState,
        onDismiss = controller::dismiss,
        onUpdateNow = controller::startDownload,
        onCancelDownload = controller::dismiss,
        onInstallApk = controller::installApk,
        onRetry = (currentState as? UpdateFlowState.Error)?.update?.let { failedUpdate ->
            { controller.startDownload(failedUpdate) }
        },
    )
}

private val SuccessGreen = Color(0xFF22C55E)

@Composable
fun UpdateDialog(
    state: UpdateFlowState,
    onDismiss: () -> Unit,
    onUpdateNow: (AppUpdate) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallApk: ((AppUpdate, File) -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
) {
    val canDismiss = state !is UpdateFlowState.Downloading && state !is UpdateFlowState.Installing
    val useGlass = isAppGlassActive()
    val maxDialogHeight = (LocalConfiguration.current.screenHeightDp - 48).coerceAtLeast(240).dp

    AppGlassModalOverlay(
        onDismissRequest = { if (canDismiss) onDismiss() },
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 460.dp)
            .heightIn(max = maxDialogHeight),
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (useGlass) {
            null
        } else {
            BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        },
        dismissOnBackPress = canDismiss,
        dismissOnClickOutside = canDismiss,
    ) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "update_flow_animation",
        ) { targetStep ->
            when (targetStep) {
                UpdateStep.AVAILABLE -> (state as? UpdateFlowState.Available)?.let {
                    UpdateAvailableContent(
                        update = it.update,
                        onDismiss = onDismiss,
                        onUpdateNow = { onUpdateNow(it.update) },
                    )
                }

                UpdateStep.DOWNLOADING -> (state as? UpdateFlowState.Downloading)?.let {
                    UpdateDownloadingContent(state = it, onCancel = onCancelDownload)
                }

                UpdateStep.INSTALLING -> UpdateInstallingContent()

                UpdateStep.PERMISSION_REQUIRED -> (state as? UpdateFlowState.PermissionRequired)?.let {
                    UpdatePermissionContent(
                        onInstall = { onInstallApk?.invoke(it.update, it.apk) ?: onUpdateNow(it.update) },
                        onDismiss = onDismiss,
                    )
                }

                UpdateStep.UP_TO_DATE -> (state as? UpdateFlowState.UpToDate)?.let {
                    UpdateStatusContent(
                        isError = false,
                        title = stringResource(R.string.update_up_to_date),
                        subtitle = "Playora v${it.version}",
                        onDismiss = onDismiss,
                    )
                }

                UpdateStep.ERROR -> (state as? UpdateFlowState.Error)?.let {
                    UpdateStatusContent(
                        isError = true,
                        title = stringResource(R.string.update_failed),
                        subtitle = it.message,
                        onDismiss = onDismiss,
                        onRetry = onRetry,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateAvailableContent(
    update: AppUpdate,
    onDismiss: () -> Unit,
    onUpdateNow: () -> Unit,
) {
    val useGlass = isAppGlassActive()
    val innerBg = if (useGlass) rememberGlassInnerContainerColor() else MaterialTheme.colorScheme.surfaceContainerLow
    val innerBorder = if (useGlass) rememberGlassInnerBorderColor() else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val pillBg = if (useGlass) rememberGlassInnerContainerColor() else MaterialTheme.colorScheme.surfaceContainerHighest
    val changelogItems = remember(update.notes) { parseChangelogLines(update.notes) }
    val formattedSize = remember(update.size) { formatFileSize(update.size) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(pillBg, CircleShape)
                    .border(0.85.dp, innerBorder, CircleShape)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.Close,
                    contentDescription = stringResource(R.string.cancel),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                )
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(LocalAccentBrush.current),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen)
                        .border(2.dp, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.ArrowDownward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.update_available_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.update_available_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = pillBg,
                border = BorderStroke(0.85.dp, innerBorder),
            ) {
                Text(
                    text = "v${update.version}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            Surface(
                shape = CircleShape,
                color = SuccessGreen.copy(alpha = 0.14f),
                border = BorderStroke(0.85.dp, SuccessGreen.copy(alpha = 0.34f)),
            ) {
                Text(
                    text = stringResource(if (update.isPrerelease) R.string.update_prerelease else R.string.update_stable),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = SuccessGreen,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InfoCard(
                icon = AppIcons.ArrowDownward,
                title = formattedSize,
                subtitle = stringResource(R.string.update_download_size),
                modifier = Modifier.weight(1f),
            )
            if (update.releaseDate.isNotBlank()) {
                InfoCard(
                    icon = AppIcons.Calendar,
                    title = update.releaseDate,
                    subtitle = stringResource(R.string.update_release_date),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (changelogItems.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.update_whats_new),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = CircleShape,
                    color = pillBg,
                    border = BorderStroke(0.85.dp, innerBorder),
                ) {
                    Text(
                        text = stringResource(R.string.update_changes, changelogItems.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(innerBg)
                    .border(0.85.dp, innerBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                changelogItems.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        ConcentricGlassPill(
            onClick = onUpdateNow,
            style = ConcentricPillStyle.PRIMARY,
            outerRadius = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Icon(
                imageVector = AppIcons.ArrowDownward,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.update_now),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(8.dp))

        ConcentricGlassPill(
            onClick = onDismiss,
            style = ConcentricPillStyle.NEUTRAL,
            outerRadius = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            Text(
                text = stringResource(R.string.update_later),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val useGlass = isAppGlassActive()
    val cardBg = if (useGlass) rememberGlassInnerContainerColor() else MaterialTheme.colorScheme.surfaceContainerLow
    val cardBorder = if (useGlass) rememberGlassInnerBorderColor() else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val iconBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(0.85.dp, cardBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp),
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun UpdateDownloadingContent(
    state: UpdateFlowState.Downloading,
    onCancel: () -> Unit,
) {
    val useGlass = isAppGlassActive()
    val effectiveTotal = state.totalBytes.takeIf { it > 0 } ?: state.update.size
    val totalLabel = if (effectiveTotal > 0) " • ${formatFileSize(effectiveTotal)}" else ""
    val trackColor = if (useGlass) {
        rememberGlassInnerContainerColor()
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(LocalAccentBrush.current),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(54.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.update_downloading),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "v${state.update.version}$totalLabel",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(18.dp))

        if (effectiveTotal > 0) {
            LinearProgressIndicator(
                progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = trackColor,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
        } else {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = trackColor,
                gapSize = 0.dp,
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = formatDownloadProgress(state.downloadedBytes, effectiveTotal, state.progressPercent),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(20.dp))

        ConcentricGlassPill(
            onClick = onCancel,
            style = ConcentricPillStyle.NEUTRAL,
            outerRadius = 24.dp,
            fillWidth = false,
            modifier = Modifier.height(44.dp),
        ) {
            Text(
                text = stringResource(R.string.cancel),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun UpdateInstallingContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 4.dp,
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.update_installing),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.update_installing_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun UpdatePermissionContent(
    onInstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f))
                .border(1.5.dp, accent.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.ArrowDownward,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.permission_request),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.update_install_permission),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(20.dp))

        ConcentricGlassPill(
            onClick = onInstall,
            style = ConcentricPillStyle.PRIMARY,
            outerRadius = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.install_update),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(8.dp))

        ConcentricGlassPill(
            onClick = onDismiss,
            style = ConcentricPillStyle.NEUTRAL,
            outerRadius = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            Text(
                text = stringResource(R.string.update_later),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun UpdateStatusContent(
    isError: Boolean,
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    onRetry: (() -> Unit)? = null,
) {
    val badgeColor = if (isError) MaterialTheme.colorScheme.error else SuccessGreen
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.14f))
                .border(1.5.dp, badgeColor.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isError) AppIcons.Info else AppIcons.Check,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(30.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(22.dp))

        if (isError && onRetry != null) {
            ConcentricGlassPill(
                onClick = onRetry,
                style = ConcentricPillStyle.PRIMARY,
                outerRadius = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(
                    text = stringResource(R.string.retry),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        ConcentricGlassPill(
            onClick = onDismiss,
            style = if (isError && onRetry != null) ConcentricPillStyle.NEUTRAL else ConcentricPillStyle.TONAL,
            outerRadius = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(if (isError && onRetry != null) R.string.close else R.string.okay),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

internal fun parseChangelogLines(notes: String): List<String> = notes
    .lines()
    .map { it.trim() }
    .filter { it.isNotEmpty() && !it.startsWith("#") }
    .map { line ->
        line.removePrefix("-")
            .removePrefix("*")
            .removePrefix("•")
            .trim()
    }
    .filter { it.isNotEmpty() }

internal fun formatDownloadProgress(
    downloadedBytes: Long,
    totalBytes: Long,
    progressPercent: Int,
): String {
    val downloadedLabel = formatFileSize(downloadedBytes)
    return if (totalBytes > 0L) {
        "$downloadedLabel of ${formatFileSize(totalBytes)} ($progressPercent%)"
    } else {
        "$downloadedLabel downloaded"
    }
}

internal fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}

package com.sipun.playora.feature.player.state

import android.app.AppOpsManager
import android.app.PendingIntent
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.Rect
import android.graphics.drawable.Icon
import android.os.Process
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.DisposableEffectResult
import androidx.compose.runtime.DisposableEffectScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.app.PictureInPictureParamsCompat
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getSystemService
import androidx.core.net.toUri
import androidx.core.pip.PictureInPictureDelegate
import androidx.core.pip.VideoPlaybackPictureInPicture
import androidx.media3.common.Player
import androidx.media3.common.listen
import com.sipun.playora.core.common.Logger
import com.sipun.playora.core.common.extensions.isPipFeatureSupported

@Composable
fun rememberPictureInPictureState(
    player: Player,
    autoEnter: Boolean = true,
): PictureInPictureState {
    val activity = LocalActivity.current
    val pictureInPictureState = remember(player, activity, autoEnter) {
        PictureInPictureState(
            player = player,
            activity = activity as ComponentActivity,
            autoEnter = autoEnter,
        )
    }
    DisposableEffect(key1 = activity, key2 = pictureInPictureState) {
        pictureInPictureState.handleListeners(disposableEffectScope = this)
    }
    LaunchedEffect(key1 = player, key2 = pictureInPictureState) { pictureInPictureState.observe() }
    return pictureInPictureState
}

@Stable
class PictureInPictureState(
    private val player: Player,
    private val activity: ComponentActivity,
    private val autoEnter: Boolean = true,
) {
    companion object {
        private const val PIP_INTENT_ACTION = "pip_action"
        private const val PIP_INTENT_ACTION_CODE = "pip_action_code"
        private const val PIP_ACTION_PLAY = 1
        private const val PIP_ACTION_PAUSE = 2
        private const val PIP_ACTION_NEXT = 3
        private const val PIP_ACTION_PREVIOUS = 4
        private const val MIN_ASPECT_RATIO = 0.4184f
        private const val MAX_ASPECT_RATIO = 2.39f
    }

    val isPipSupported: Boolean = activity.isPipFeatureSupported

    val hasPipPermission: Boolean
        get() = if (isPipSupported) {
            val appOps = getSystemService(
                activity,
                AppOpsManager::class.java,
            ) ?: return true
            val mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_PICTURE_IN_PICTURE,
                Process.myUid(),
                activity.packageName,
            )
            mode == AppOpsManager.MODE_ALLOWED || mode == AppOpsManager.MODE_DEFAULT
        } else {
            true
        }

    var isInPictureInPictureMode: Boolean by mutableStateOf(value = false)
        private set

    private val pictureInPicture: VideoPlaybackPictureInPicture? = if (isPipSupported) {
        VideoPlaybackPictureInPicture(
            provider = activity,
            ContextCompat.getMainExecutor(activity),
        )
    } else {
        null
    }

    private var aspectRatio: Rational? = null
    private var sourceRectHint: Rect? = null
    private var actions: List<RemoteAction> = emptyList()

    fun setVideoViewRect(rect: Rect) {
        if (pictureInPicture == null) return

        if (activity.isInPictureInPictureMode && !isInPictureInPictureMode) return
        if (rect.width() <= 0 || rect.height() <= 0) return

        val newSourceRectHint = Rect(rect)
        val newAspectRatio = Rational(
            newSourceRectHint.width(),
            newSourceRectHint.height(),
        ).takeIf { it.toFloat() in MIN_ASPECT_RATIO..MAX_ASPECT_RATIO }

        var changed = false
        if (newAspectRatio != null && newAspectRatio != aspectRatio) {
            aspectRatio = newAspectRatio
            changed = true
        }
        if (newSourceRectHint != sourceRectHint) {
            sourceRectHint = newSourceRectHint
            changed = true
        }

        if (changed) applyPictureInPictureParams()
    }

    fun enterPictureInPictureMode(): Boolean {
        return !isInPictureInPictureMode && try {
            val builder = android.app.PictureInPictureParams.Builder()
            val r = aspectRatio
            if (r != null && r.numerator > 0 && r.denominator > 0 &&
                r.toFloat() in MIN_ASPECT_RATIO..MAX_ASPECT_RATIO
            ) {
                builder.setAspectRatio(r)
            }
            sourceRectHint?.let(builder::setSourceRectHint)
            if (actions.isNotEmpty()) {
                builder.setActions(actions)
            }
            builder.setSeamlessResizeEnabled(true)
            try {
                activity.enterPictureInPictureMode(builder.build())
            } catch (_: Exception) {
                activity.enterPictureInPictureMode(
                    android.app.PictureInPictureParams.Builder().build(),
                )
            }
        } catch (_: Exception) {
            try {
                activity.enterPictureInPictureMode(
                    android.app.PictureInPictureParams.Builder().build(),
                )
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openPictureInPictureSettings() {
        val intent = Intent("android.settings.PICTURE_IN_PICTURE_SETTINGS").apply {
            data = "package:${activity.packageName}".toUri()
        }
        activity.startActivity(intent)
    }

    fun handleListeners(disposableEffectScope: DisposableEffectScope): DisposableEffectResult =
        with(receiver = disposableEffectScope) {
            val pipBroadcastReceiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    if (intent == null || intent.action != PIP_INTENT_ACTION) return
                    when (
                        intent.getIntExtra(
                            PIP_INTENT_ACTION_CODE,
                            0,
                        )
                    ) {
                        PIP_ACTION_PLAY -> player.play()
                        PIP_ACTION_PAUSE -> player.pause()
                        PIP_ACTION_NEXT -> player.seekToNext()
                        PIP_ACTION_PREVIOUS -> player.seekToPrevious()
                    }
                }
            }

            val eventListener = object : PictureInPictureDelegate.OnPictureInPictureEventListener {
                override fun onPictureInPictureEvent(
                    event: PictureInPictureDelegate.Event,
                    config: Configuration?,
                ) {
                    when (event) {

                        PictureInPictureDelegate.Event.ENTER_ANIMATION_START,
                        PictureInPictureDelegate.Event.ENTERED,
                            -> onEnterPictureInPictureMode(receiver = pipBroadcastReceiver)

                        PictureInPictureDelegate.Event.EXITED -> onExitPictureInPictureMode(
                            receiver = pipBroadcastReceiver,
                        )

                        else -> Unit
                    }
                }
            }

            pictureInPicture?.addOnPictureInPictureEventListener(
                ContextCompat.getMainExecutor(activity),
                listener = eventListener,
            )

            return onDispose {
                pictureInPicture?.removeOnPictureInPictureEventListener(listener = eventListener)
                pictureInPicture?.close()
                try {
                    activity.unregisterReceiver(pipBroadcastReceiver)
                } catch (_: Throwable) {
                }
            }
        }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    suspend fun observe() {
        updatePictureInPictureActions()
        applyPictureInPictureParams()

        player.listen { events ->
            if (events.contains(Player.EVENT_IS_PLAYING_CHANGED)) {
                updatePictureInPictureActions()
                applyPictureInPictureParams()
            }
        }
    }

    private fun onEnterPictureInPictureMode(receiver: BroadcastReceiver) {
        if (isInPictureInPictureMode) return
        isInPictureInPictureMode = true
        ContextCompat.registerReceiver(
            activity,
            receiver,
            IntentFilter(PIP_INTENT_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    private fun onExitPictureInPictureMode(receiver: BroadcastReceiver) {
        isInPictureInPictureMode = false
        try {
            activity.unregisterReceiver(receiver)
        } catch (_: Throwable) {
        }
    }

    private fun updatePictureInPictureActions() {
        if (pictureInPicture == null) return

        actions = listOf(
            createPipAction(
                context = activity,
                title = "skip to previous",
                icon = android.R.drawable.ic_media_previous,
                actionCode = PIP_ACTION_PREVIOUS,
            ),
            if (player.isPlaying) {
                createPipAction(
                    context = activity,
                    title = "pause",
                    icon = android.R.drawable.ic_media_pause,
                    actionCode = PIP_ACTION_PAUSE,
                )
            } else {
                createPipAction(
                    context = activity,
                    title = "play",
                    icon = android.R.drawable.ic_media_play,
                    actionCode = PIP_ACTION_PLAY,
                )
            },
            createPipAction(
                context = activity,
                title = "skip to next",
                icon = android.R.drawable.ic_media_next,
                actionCode = PIP_ACTION_NEXT,
            ),
        )
    }

    private fun buildPictureInPictureParams(): PictureInPictureParamsCompat =
        PictureInPictureParamsCompat.Builder().apply {
            setActions(actions = actions)
            setSeamlessResizeEnabled(seamlessResizeEnabled = true)
            setEnabled(enabled = autoEnter && player.isPlaying)
            aspectRatio?.let { setAspectRatio(aspectRatio = it) }
            sourceRectHint?.let { setSourceRectHint(sourceRectHint = it) }
        }.build()

    private fun applyPictureInPictureParams() {
        val pictureInPicture = pictureInPicture ?: return
        try {
            pictureInPicture.setPictureInPictureParams(
                pictureInPictureParamsCompat = buildPictureInPictureParams(),
            )
        } catch (e: IllegalStateException) {
            Logger.logError("PictureInPictureState", "Failed to apply PiP params: ${e.message}")
        }
    }

    private fun createPipAction(
        context: Context,
        title: String,
        @DrawableRes icon: Int,
        actionCode: Int,
    ): RemoteAction = RemoteAction(
        Icon.createWithResource(
            context,
            icon,
        ),
        title,
        title,
        PendingIntent.getBroadcast(
            context,
            actionCode,
            Intent(PIP_INTENT_ACTION).apply {
                putExtra(
                    PIP_INTENT_ACTION_CODE,
                    actionCode,
                )
                setPackage(context.packageName)
            },
            PendingIntent.FLAG_IMMUTABLE,
        ),
    )
}

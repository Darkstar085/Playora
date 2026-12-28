package com.sipun.playora.core.ui.theme

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.itshedimisawi.vitro.Glass
import io.github.itshedimisawi.vitro.GlassAppearance
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.GlassEffectState
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme
import io.github.itshedimisawi.vitro.ScrollEdgeEffectStyle
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.glassEffect
import io.github.itshedimisawi.vitro.glassEffectContainer
import io.github.itshedimisawi.vitro.scrollEdgeEffect
import kotlinx.coroutines.launch
import kotlin.math.abs

val LocalLiquidGlassEnabled = staticCompositionLocalOf { true }
val LocalGlassBackdrop = compositionLocalOf<GlassBackdrop?> { null }
val LocalInsideGlassBackdrop = staticCompositionLocalOf { false }
val LocalIsHighContrastDarkTheme = staticCompositionLocalOf { false }

@Composable
fun rememberAppGlass(
    tint: Color = Color.Unspecified,
    interactive: Boolean = false,
    clear: Boolean = false,
    dimmed: Float = 0f,
    forceDark: Boolean = false,
    blurRadius: Dp? = null,
): Glass {
    val enabled = LocalLiquidGlassEnabled.current
    val highContrastDark = LocalIsHighContrastDarkTheme.current
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    return remember(
        enabled,
        highContrastDark,
        isDark,
        tint,
        interactive,
        clear,
        dimmed,
        forceDark,
        blurRadius,
    ) {
        if (!enabled) {
            Glass.Identity
        } else {
            val base = if (clear) Glass.Clear else Glass.Regular
            val effectiveBlur = blurRadius ?: if (clear) 8.dp else 12.dp
            var glass = base.copy(
                blurRadius = effectiveBlur,
                refractionHeight = if (clear) 12.dp else 14.dp,
                refractionAmount = if (clear) 22.dp else 28.dp,
                dispersion = 0.03f,
                saturation = if (clear) 1.18f else 1.24f,
                brightness = when {
                    forceDark || isDark -> if (clear) 0.02f else 0.02f
                    clear -> 0.04f
                    tint.isSpecified -> 0.06f
                    else -> 0.14f
                },
                highlightIntensity = when {
                    forceDark || isDark -> if (highContrastDark) 1.35f else 1.25f
                    else -> 1.18f
                },
            )
            if (forceDark) {
                glass = glass.copy(appearance = GlassAppearance.Dark)
            }
            if (tint.isSpecified) {
                glass = glass.tint(tint)
            } else if (!isDark && !forceDark && !clear) {
                glass = glass.tint(Color.White.copy(alpha = 0.36f))
            } else if ((isDark || forceDark) && !clear) {
                glass = glass.tint(
                    if (highContrastDark) {
                        Color.White.copy(alpha = 0.08f)
                    } else {
                        Color.White.copy(alpha = 0.06f)
                    },
                )
            }
            if (dimmed > 0f) {
                glass = glass.dimmed(dimmed)
            }
            if (interactive) {
                glass = glass.interactive()
            }
            if (!isDark && !forceDark) {
                glass = glass.copy(
                    shadowRadius = if (tint.isSpecified) 10.dp else 8.dp,
                    shadowOffset = if (tint.isSpecified) 3.dp else 2.dp,
                    shadowOpacity = if (tint.isSpecified) 0.09f else 0.055f,
                )
            }
            glass
        }
    }
}

@Composable
fun Modifier.appGlassSurface(
    shape: CornerBasedShape = CircleShape,
    tint: Color = Color.Unspecified,
    interactive: Boolean = false,
    clear: Boolean = false,
    dimmed: Float = 0f,
    forceDark: Boolean = false,
    blurRadius: Dp? = null,
    state: GlassEffectState? = null,
    interactionSource: InteractionSource? = null,
    fallbackBackground: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    fallbackBorder: BorderStroke? = null,
): Modifier {
    val enabled = LocalLiquidGlassEnabled.current
    val backdrop = LocalGlassBackdrop.current
    val insideBackdrop = LocalInsideGlassBackdrop.current
    return if (enabled && backdrop != null && !insideBackdrop) {
        this.glassEffect(
            backdrop = backdrop,
            glass = rememberAppGlass(
                tint = tint,
                interactive = interactive,
                clear = clear,
                dimmed = dimmed,
                forceDark = forceDark,
                blurRadius = blurRadius,
            ),
            shape = shape,
            state = state,
            interactionSource = interactionSource,
        )
    } else {
        this
            .clip(shape)
            .background(fallbackBackground, shape)
            .let { mod ->
                if (fallbackBorder != null) mod.border(fallbackBorder, shape) else mod
            }
    }
}

fun Modifier.appGlassBackdrop(
    backdrop: GlassBackdrop?,
    enabled: Boolean,
): Modifier = if (enabled && (backdrop != null)) this.glassBackdrop(backdrop) else this

@Composable
fun AppGlassBackdropBox(
    backdrop: GlassBackdrop?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    pageColor: Color = MaterialTheme.colorScheme.background,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    enableScrollEdgeEffect: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .appGlassBackdrop(backdrop, enabled = enabled)
            .background(pageColor)
            .let { mod ->
                if (enabled && enableScrollEdgeEffect) {
                    mod.appScrollEdgeEffect(
                        topPadding = topPadding,
                        bottomPadding = bottomPadding,
                        pageColor = pageColor,
                        enabled = true,
                    )
                } else {
                    mod
                }
            },
    ) {
        CompositionLocalProvider(LocalInsideGlassBackdrop provides true) {
            content()
        }
    }
}

fun Modifier.appGlassContainer(
    enabled: Boolean,
): Modifier = if (enabled) this.glassEffectContainer() else this

@Composable
fun Modifier.appScrollEdgeEffect(
    topPadding: Dp,
    bottomPadding: Dp,
    pageColor: Color = MaterialTheme.colorScheme.background,
    enabled: Boolean = LocalLiquidGlassEnabled.current,
): Modifier {
    if (!enabled) return this
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val effectiveTop = if (statusTop > 0.dp) statusTop else topPadding
    val effectiveBottom = if (navBottom > 0.dp) navBottom else bottomPadding
    return this.scrollEdgeEffect(
        top = effectiveTop,
        bottom = effectiveBottom,
        style = if (isDark) ScrollEdgeEffectStyle.Automatic else ScrollEdgeEffectStyle.Soft,
        color = pageColor,
    )
}

@Composable
fun rememberGlassContentColor(
    state: GlassEffectState?,
    fallback: Color = MaterialTheme.colorScheme.onSurface,
): Color {
    val enabled = LocalLiquidGlassEnabled.current
    val backdrop = LocalGlassBackdrop.current
    val insideBackdrop = LocalInsideGlassBackdrop.current
    return if (enabled && backdrop != null && !insideBackdrop && state != null && state.contentColor.isSpecified) {
        state.contentColor
    } else {
        fallback
    }
}

@Composable
fun isAppGlassActive(): Boolean =
    LocalLiquidGlassEnabled.current && LocalGlassBackdrop.current != null

@Composable
fun rememberGlassOverlayTint(): Color {
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    val highContrastDark = LocalIsHighContrastDarkTheme.current
    return when {
        isDark && highContrastDark -> Color(0x8812161E)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.44f)
        else -> Color.White.copy(alpha = 0.34f)
    }
}

@Composable
fun rememberGlassOverlayBorderColor(): Color {
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    return if (isDark) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.White.copy(alpha = 0.85f)
    }
}

@Composable
fun rememberGlassInnerContainerColor(): Color {
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    return if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.055f)
    }
}

@Composable
fun rememberGlassInnerBorderColor(): Color {
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    return if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.36f)
    }
}

@Composable
fun AppGlassModalOverlay(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(28.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    border: BorderStroke? = null,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    content: @Composable () -> Unit,
) {
    val useGlass = isAppGlassActive()
    if (useGlass) {
        val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
        val progress = remember { Animatable(0f) }
        val noOpInteraction = remember { MutableInteractionSource() }
        val glassTint = rememberGlassOverlayTint()
        val glassBorder = border ?: BorderStroke(0.85.dp, rememberGlassOverlayBorderColor())

        LaunchedEffect(Unit) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 440f,
                ),
            )
        }

        BackHandler(enabled = dismissOnBackPress) {
            onDismissRequest()
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = (if (isDark) 0.44f else 0.22f) * progress.value),
                    )
                    .clickable(
                        interactionSource = noOpInteraction,
                        indication = null,
                        onClick = {
                            if (dismissOnClickOutside) {
                                onDismissRequest()
                            }
                        },
                    ),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .then(modifier)
                    .graphicsLayer {
                        alpha = progress.value
                        val scale = 0.94f + (0.06f * progress.value)
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(shape),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .appGlassSurface(
                            shape = shape,
                            tint = glassTint,
                            blurRadius = 18.dp,
                            fallbackBackground = containerColor,
                        )
                        .border(glassBorder, shape),
                )
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurface,
                    LocalInsideGlassBackdrop provides true,
                ) {
                    content()
                }
            }
        }
    } else {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                dismissOnBackPress = dismissOnBackPress,
                dismissOnClickOutside = dismissOnClickOutside,
                usePlatformDefaultWidth = false,
            ),
        ) {
            Surface(
                modifier = modifier,
                shape = shape,
                color = containerColor,
                border = border,
                content = content,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppGlassBottomSheetOverlay(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable ColumnScope.() -> Unit,
) {
    val useGlass = isAppGlassActive()
    if (useGlass) {
        val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
        val density = LocalDensity.current
        val enterOffsetPx = with(density) { 420.dp.toPx() }
        val dismissThresholdPx = with(density) { 120.dp.toPx() }
        val offsetY = remember { Animatable(enterOffsetPx) }
        val enterScale = remember { Animatable(0.92f) }
        val backdropProgress = remember { Animatable(0f) }
        var isDismissing by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        val noOpInteraction = remember { MutableInteractionSource() }
        val glassTint = rememberGlassOverlayTint()
        val glassBorder = rememberGlassBarBorderStroke()
        val sheetShape = RoundedCornerShape(30.dp)

        fun animateDismiss() {
            if (isDismissing) return
            isDismissing = true
            scope.launch {
                val exitOffset = launch {
                    offsetY.animateTo(
                        targetValue = enterOffsetPx,
                        animationSpec = tween(durationMillis = 220),
                    )
                }
                val exitScale = launch {
                    enterScale.animateTo(
                        targetValue = 0.94f,
                        animationSpec = tween(durationMillis = 220),
                    )
                }
                val exitBackdrop = launch {
                    backdropProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 220),
                    )
                }
                exitOffset.join()
                exitScale.join()
                exitBackdrop.join()
                onDismissRequest()
            }
        }

        LaunchedEffect(Unit) {
            launch {
                backdropProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 200),
                )
            }
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.62f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            launch {
                enterScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.58f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }

        BackHandler(onBack = ::animateDismiss)

        val dragFraction = (offsetY.value / dismissThresholdPx).coerceIn(0f, 1f)
        val stretchFactor = (-offsetY.value / 1400f).coerceIn(0f, 0.04f)
        val verticalDragModifier = Modifier.pointerInput(Unit) {
            detectVerticalDragGestures(
                onVerticalDrag = { change, dragAmount ->
                    if (isDismissing) return@detectVerticalDragGestures
                    change.consume()
                    val next = offsetY.value + dragAmount
                    val adjusted = if (next < 0f) {
                        val resistance = 0.28f / (1f + abs(offsetY.value) / 90f)
                        offsetY.value + (dragAmount * resistance)
                    } else {
                        next
                    }
                    scope.launch {
                        offsetY.snapTo(adjusted)
                    }
                },
                onDragEnd = {
                    if (isDismissing) return@detectVerticalDragGestures
                    if (offsetY.value > dismissThresholdPx) {
                        animateDismiss()
                    } else {
                        scope.launch {
                            offsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.58f,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            )
                        }
                    }
                },
                onDragCancel = {
                    if (isDismissing) return@detectVerticalDragGestures
                    scope.launch {
                        offsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.58f,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        )
                    }
                },
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(
                            alpha = (if (isDark) 0.45f else 0.22f) * backdropProgress.value * (1f - dragFraction),
                        ),
                    )
                    .clickable(
                        interactionSource = noOpInteraction,
                        indication = null,
                        onClick = ::animateDismiss,
                    ),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .then(modifier)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        translationY = offsetY.value
                        scaleY = enterScale.value + stretchFactor
                        scaleX = enterScale.value - (stretchFactor * 0.55f)
                    }
                    .then(verticalDragModifier),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .appGlassSurface(
                            shape = sheetShape,
                            tint = glassTint,
                            blurRadius = 18.dp,
                            fallbackBackground = containerColor,
                        )
                        .border(glassBorder, sheetShape),
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f)),
                        )
                    }
                    CompositionLocalProvider(
                        LocalContentColor provides MaterialTheme.colorScheme.onSurface,
                        LocalInsideGlassBackdrop provides true,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            content = content,
                        )
                    }
                }
            }
        }
    } else {
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = containerColor,
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
                )
            },
            content = content,
        )
    }
}

@Composable
fun AppDarkGlassSheet(
    shape: CornerBasedShape,
    modifier: Modifier = Modifier,
    fallbackColor: Color = Color(0xF012171E),
    fallbackBorder: BorderStroke? = BorderStroke(1.dp, Color(0xFF26323D)),
    shadowElevation: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    val useGlass = LocalLiquidGlassEnabled.current && LocalGlassBackdrop.current != null
    if (useGlass) {
        Box(
            modifier = modifier
                .appGlassSurface(
                    shape = shape,
                    tint = Color(0xA812171E),
                    clear = true,
                    dimmed = 0.22f,
                    forceDark = true,
                    blurRadius = 18.dp,
                    fallbackBackground = fallbackColor,
                    fallbackBorder = fallbackBorder,
                )
                .border(
                    width = 0.85.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.04f),
                        ),
                    ),
                    shape = shape,
                ),
        ) {
            CompositionLocalProvider(LocalInsideGlassBackdrop provides true) {
                content()
            }
        }
    } else {
        Surface(
            shape = shape,
            color = fallbackColor,
            border = fallbackBorder,
            shadowElevation = shadowElevation,
            modifier = modifier,
            content = content,
        )
    }
}

@Composable
fun rememberGlassCardTint(): Color {
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    val highContrastDark = LocalIsHighContrastDarkTheme.current
    return when {
        isDark && highContrastDark -> Color(0xFF131820).copy(alpha = 0.90f)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
        else -> Color.White.copy(alpha = 0.86f)
    }
}

@Composable
fun rememberGlassCardBorderColor(): Color {
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    val highContrastDark = LocalIsHighContrastDarkTheme.current
    return when {
        isDark && highContrastDark -> Color.White.copy(alpha = 0.16f)
        isDark -> Color.White.copy(alpha = 0.13f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
    }
}

@Composable
fun rememberGlassCardBorderBrush(): Brush {
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    val highContrastDark = LocalIsHighContrastDarkTheme.current
    return remember(isDark, highContrastDark) {
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (highContrastDark) 0.46f else 0.42f),
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.06f),
                ),
                start = Offset.Zero,
                end = Offset(420f, 420f),
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.98f),
                    Color.White.copy(alpha = 0.45f),
                    Color.Black.copy(alpha = 0.08f),
                ),
                start = Offset.Zero,
                end = Offset(420f, 420f),
            )
        }
    }
}

@Composable
fun rememberGlassBarBorderStroke(forceDark: Boolean = false): BorderStroke {
    val isDark = forceDark || (LocalGlassDarkTheme.current ?: isSystemInDarkTheme())
    return BorderStroke(
        width = 0.85.dp,
        brush = if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.06f),
                ),
                start = Offset.Zero,
                end = Offset(420f, 420f),
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.98f),
                    Color.White.copy(alpha = 0.45f),
                    Color.Black.copy(alpha = 0.08f),
                ),
                start = Offset.Zero,
                end = Offset(420f, 420f),
            )
        },
    )
}

@Composable
fun AppGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: () -> Unit = {},
    forceDark: Boolean = false,
    activeTrackColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = Color.Unspecified,
) {
    val glassEnabled = LocalLiquidGlassEnabled.current
    val clampedValue = value.coerceIn(valueRange)
    val sliderState = key(valueRange, steps) {
        rememberSliderState(
            value = clampedValue,
            steps = steps,
            trackRange = valueRange,
        )
    }
    SideEffect {
        if (abs(sliderState.value - clampedValue) > 0.0001f) {
            sliderState.value = clampedValue
        }
    }

    if (glassEnabled) {
        val isDark = forceDark || (LocalGlassDarkTheme.current ?: isSystemInDarkTheme())
        val interactionSource = remember { MutableInteractionSource() }
        val isDragged by interactionSource.collectIsDraggedAsState()
        val isPressed by interactionSource.collectIsPressedAsState()
        val isActive = isDragged || isPressed
        val thumbWidth by animateDpAsState(
            targetValue = if (isActive) 30.dp else 26.dp,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
            label = "glassSliderThumbWidth",
        )
        val thumbHeight by animateDpAsState(
            targetValue = if (isActive) 21.dp else 18.dp,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
            label = "glassSliderThumbHeight",
        )
        val resolvedInactive = when {
            inactiveTrackColor.isSpecified -> inactiveTrackColor
            isDark -> Color.White.copy(alpha = if (enabled) 0.16f else 0.08f)
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.13f else 0.06f)
        }
        val trackBorderColor = if (isDark) {
            Color.White.copy(alpha = if (enabled) 0.16f else 0.08f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (enabled) 0.50f else 0.25f)
        }
        val resolvedActive = activeTrackColor.copy(alpha = if (enabled) 0.90f else 0.38f)
        val thumbFallback = if (isDark) {
            Color.White.copy(alpha = if (enabled) 0.92f else 0.45f)
        } else {
            Color.White.copy(alpha = if (enabled) 0.96f else 0.55f)
        }
        val thumbBorder = if (isDark) {
            Color.White.copy(alpha = if (enabled) 0.68f else 0.25f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (enabled) 0.45f else 0.22f)
        }
        val canUseShaderThumb = LocalGlassBackdrop.current != null && !LocalInsideGlassBackdrop.current

        Slider(
            state = sliderState,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            enabled = enabled,
            interactionSource = interactionSource,
            modifier = modifier.height(30.dp),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(width = thumbWidth, height = thumbHeight)
                        .then(
                            if (!canUseShaderThumb) {
                                Modifier.shadow(
                                    elevation = if (enabled) 3.dp else 0.dp,
                                    shape = CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .appGlassSurface(
                            shape = CircleShape,
                            clear = true,
                            tint = Color.White.copy(
                                alpha = when {
                                    !enabled -> 0.42f
                                    isActive -> 0.36f
                                    else -> 0.72f
                                },
                            ),
                            forceDark = forceDark,
                            interactive = enabled,
                            interactionSource = interactionSource,
                            fallbackBackground = thumbFallback,
                        )
                        .border(0.75.dp, thumbBorder, CircleShape),
                )
            },
            track = { state ->
                val span = valueRange.endInclusive - valueRange.start
                val fraction = if (span > 0f) {
                    ((state.value - valueRange.start) / span).coerceIn(0f, 1f)
                } else {
                    0f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(resolvedInactive)
                        .border(0.5.dp, trackBorderColor, CircleShape),
                ) {
                    if (fraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = fraction)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(resolvedActive),
                        )
                    }
                }
            },
        )
    } else {
        Slider(
            state = sliderState,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            modifier = modifier,
            enabled = enabled,
            colors = SliderDefaults.colors(),
        )
    }
}

@Composable
fun ConcentricGlassPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outerRadius: Dp = 28.dp,
    inset: Dp = 4.dp,
    innerTint: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
    contentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable RowScope.() -> Unit,
) {
    val outerShape = RoundedCornerShape(outerRadius)
    val innerRadius = (outerRadius - inset - 0.85.dp).coerceAtLeast(outerRadius / 2f)
    val innerShape = RoundedCornerShape(innerRadius)
    val glassActive = isAppGlassActive()
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clip(outerShape)
            .appGlassSurface(
                shape = outerShape,
                interactive = enabled,
                interactionSource = interactionSource,
                fallbackBackground = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                fallbackBorder = BorderStroke(
                    0.85.dp,
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                ),
            )
            .then(
                if (glassActive) {
                    Modifier.border(rememberGlassBarBorderStroke(), outerShape)
                } else {
                    Modifier
                },
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = if (glassActive) null else androidx.compose.material3.ripple(),
                onClick = onClick,
            )
            .padding(inset),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
                .background(innerTint, innerShape)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

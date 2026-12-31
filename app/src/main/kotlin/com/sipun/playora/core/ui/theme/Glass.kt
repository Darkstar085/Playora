package com.sipun.playora.core.ui.theme

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
val LocalGlassTint = staticCompositionLocalOf { 0.25f }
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
    val glassTint = LocalGlassTint.current.coerceIn(0f, 1f)
    val highContrastDark = LocalIsHighContrastDarkTheme.current
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    return remember(
        enabled,
        glassTint,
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
            val effectiveBlur = blurRadius ?: if (clear) {
                (6f + glassTint * 10f).dp
            } else {
                (8f + glassTint * 14f).dp
            }
            var glass = base.copy(
                blurRadius = effectiveBlur,
                refractionHeight = if (clear) 12.dp else 14.dp,
                refractionAmount = if (clear) 24.dp else 30.dp,
                dispersion = 0.035f,
                saturation = if (clear) 1.24f else 1.32f,
                brightness = when {
                    forceDark || isDark -> 0.04f + glassTint * 0.04f
                    clear -> 0.04f
                    tint.isSpecified -> 0.06f
                    else -> 0.08f + glassTint * 0.08f
                },
                highlightIntensity = when {
                    forceDark || isDark -> if (highContrastDark) 1.35f else 1.32f
                    else -> 1.18f
                },
            )
            if (forceDark) {
                glass = glass.copy(appearance = GlassAppearance.Dark)
            }
            if (tint.isSpecified) {
                glass = glass.tint(tint)
            } else if (!isDark && !forceDark && !clear) {
                glass = glass.tint(Color.White.copy(alpha = 0.22f + glassTint * 0.36f))
            } else if ((isDark || forceDark) && !clear) {
                glass = glass.tint(
                    Color.White.copy(
                        alpha = if (highContrastDark) 0.08f else 0.06f + glassTint * 0.14f,
                    ),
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
    val glassTint = LocalGlassTint.current.coerceIn(0f, 1f)
    val highContrastDark = LocalIsHighContrastDarkTheme.current
    return when {
        isDark && highContrastDark -> Color(0x8812161E)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.34f + glassTint * 0.34f)
        else -> Color.White.copy(alpha = 0.32f + glassTint * 0.40f)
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
        val glassBorder = border ?: rememberGlassBarBorderStroke()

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
        val scaleX by animateFloatAsState(
            targetValue = if (isActive) 1.48f else 1f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
            label = "lensLiftScaleX",
        )
        val scaleY by animateFloatAsState(
            targetValue = if (isActive) 1.42f else 1f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
            label = "lensLiftScaleY",
        )
        val thumbElevation by animateDpAsState(
            targetValue = if (enabled && isActive) 10.dp else if (enabled) 3.dp else 0.dp,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 400f),
            label = "lensLiftElevation",
        )
        val thumbFill by animateColorAsState(
            targetValue = when {
                !enabled -> Color.White.copy(alpha = 0.45f)
                isActive && isDark -> Color.White.copy(alpha = 0.24f)
                isActive -> Color.White.copy(alpha = 0.44f)
                else -> Color.White
            },
            animationSpec = tween(durationMillis = 160),
            label = "lensLiftFill",
        )
        val resolvedInactive = when {
            inactiveTrackColor.isSpecified -> inactiveTrackColor
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.16f else 0.08f)
        }
        val trackBorderColor = if (isDark) {
            Color.White.copy(alpha = if (enabled) 0.16f else 0.08f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (enabled) 0.50f else 0.25f)
        }
        val resolvedActive = activeTrackColor.copy(alpha = if (enabled) 0.92f else 0.38f)
        val thumbRimBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (enabled) 0.92f else 0.35f),
                Color.White.copy(alpha = if (enabled) 0.34f else 0.18f),
            ),
        )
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
                        .size(width = 28.dp, height = 18.dp)
                        .graphicsLayer {
                            this.scaleX = scaleX
                            this.scaleY = scaleY
                        }
                        .then(
                            if (!canUseShaderThumb) {
                                Modifier.shadow(
                                    elevation = thumbElevation,
                                    shape = CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .appGlassSurface(
                            shape = CircleShape,
                            clear = true,
                            tint = thumbFill,
                            forceDark = forceDark,
                            interactive = enabled,
                            interactionSource = interactionSource,
                            fallbackBackground = thumbFill,
                        )
                        .border(1.2.dp, thumbRimBrush, CircleShape),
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

enum class ConcentricPillStyle {
    TONAL,
    PRIMARY,
    NEUTRAL,
    DESTRUCTIVE,
}

@Composable
fun ConcentricGlassPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outerRadius: Dp = 28.dp,
    inset: Dp = 4.dp,
    fillWidth: Boolean = true,
    style: ConcentricPillStyle = ConcentricPillStyle.TONAL,
    innerTint: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    content: @Composable RowScope.() -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val error = Color(0xFFE53935)
    val resolvedOuterFill = when (style) {
        ConcentricPillStyle.TONAL -> primary.copy(alpha = 0.08f)
        ConcentricPillStyle.PRIMARY -> primary.copy(alpha = 0.16f)
        ConcentricPillStyle.NEUTRAL -> onSurface.copy(alpha = 0.05f)
        ConcentricPillStyle.DESTRUCTIVE -> error.copy(alpha = 0.10f)
    }
    val resolvedOuterBorder = when (style) {
        ConcentricPillStyle.TONAL -> primary.copy(alpha = 0.24f)
        ConcentricPillStyle.PRIMARY -> primary.copy(alpha = 0.34f)
        ConcentricPillStyle.NEUTRAL -> onSurface.copy(alpha = 0.14f)
        ConcentricPillStyle.DESTRUCTIVE -> error.copy(alpha = 0.30f)
    }
    val resolvedInnerTint = if (innerTint.isSpecified) {
        innerTint
    } else {
        when (style) {
            ConcentricPillStyle.TONAL -> primary.copy(alpha = 0.16f)
            ConcentricPillStyle.PRIMARY -> primary
            ConcentricPillStyle.NEUTRAL -> onSurface.copy(alpha = 0.06f)
            ConcentricPillStyle.DESTRUCTIVE -> error.copy(alpha = 0.16f)
        }
    }
    val resolvedContentColor = if (contentColor.isSpecified) {
        contentColor
    } else {
        when (style) {
            ConcentricPillStyle.TONAL -> primary
            ConcentricPillStyle.PRIMARY -> MaterialTheme.colorScheme.onPrimary
            ConcentricPillStyle.NEUTRAL -> onSurface
            ConcentricPillStyle.DESTRUCTIVE -> error
        }
    }
    val outerShape = RoundedCornerShape(outerRadius)
    val innerRadius = (outerRadius - inset - 0.85.dp).coerceAtLeast(outerRadius / 2f)
    val innerShape = RoundedCornerShape(innerRadius)
    val glassActive = isAppGlassActive()
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .clip(outerShape)
            .background(resolvedOuterFill, outerShape)
            .border(0.85.dp, resolvedOuterBorder, outerShape)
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
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .fillMaxHeight()
                .clip(innerShape)
                .background(resolvedInnerTint, innerShape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                content()
            }
        }
    }
}

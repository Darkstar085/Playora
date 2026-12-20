package com.sipun.playora.core.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sipun.playora.core.ui.theme.LocalGlassBackdrop
import com.sipun.playora.core.ui.theme.LocalLiquidGlassEnabled
import com.sipun.playora.core.ui.theme.appGlassSurface
import com.sipun.playora.core.ui.theme.rememberGlassBarBorderStroke
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme
import kotlin.math.roundToInt

data class OverflowMenuAction(
    val label: String,
    val icon: ImageVector,
    val isDestructive: Boolean = false,
    val onClick: () -> Unit,
)

internal data class ActiveOverflowMenu(
    val anchorBoundsInRoot: Rect,
    val actions: List<OverflowMenuAction>,
    val onDismiss: () -> Unit,
)

@Stable
class OverflowMenuController internal constructor() {
    internal var activeMenu by mutableStateOf<ActiveOverflowMenu?>(null)

    fun show(
        anchorBoundsInRoot: Rect,
        actions: List<OverflowMenuAction>,
        onDismiss: () -> Unit,
    ) {
        activeMenu = ActiveOverflowMenu(
            anchorBoundsInRoot = anchorBoundsInRoot,
            actions = actions,
            onDismiss = onDismiss,
        )
    }

    fun dismiss() {
        val current = activeMenu
        activeMenu = null
        current?.onDismiss?.invoke()
    }
}

val LocalOverflowMenuController = staticCompositionLocalOf<OverflowMenuController?> { null }

@Composable
fun OverflowMenuHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val controller = remember { OverflowMenuController() }

    CompositionLocalProvider(LocalOverflowMenuController provides controller) {
        BoxWithConstraints(
            modifier = modifier.fillMaxSize(),
        ) {
            content()

            val active = controller.activeMenu
            val visible = active != null
            if (visible) {
                BackHandler { controller.dismiss() }
            }

            if (visible) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { controller.dismiss() },
                        ),
                )
            }

            val density = LocalDensity.current
            val menuWidthPx = with(density) { 192.dp.roundToPx() }
            val edgeMarginPx = with(density) { 12.dp.roundToPx() }
            val anchorGapPx = with(density) { 4.dp.roundToPx() }
            val containerWidthPx = with(density) { maxWidth.roundToPx() }
            val containerHeightPx = with(density) { maxHeight.roundToPx() }
            var menuHeightPx by remember { mutableIntStateOf(0) }

            var lastMenu by remember { mutableStateOf<ActiveOverflowMenu?>(null) }
            if (active != null) {
                lastMenu = active
            }

            val displayMenu = active ?: lastMenu
            val anchor = displayMenu?.anchorBoundsInRoot
            val offsetX = if (anchor != null) {
                (anchor.right.roundToInt() - menuWidthPx)
                    .coerceIn(edgeMarginPx, (containerWidthPx - menuWidthPx - edgeMarginPx).coerceAtLeast(edgeMarginPx))
            } else {
                0
            }
            val openAbove = if (anchor != null && menuHeightPx > 0) {
                anchor.bottom + anchorGapPx + menuHeightPx + edgeMarginPx > containerHeightPx &&
                    anchor.top - anchorGapPx - menuHeightPx >= edgeMarginPx
            } else {
                false
            }
            val offsetY = if (anchor != null) {
                if (openAbove) {
                    (anchor.top.roundToInt() - menuHeightPx - anchorGapPx)
                        .coerceAtLeast(edgeMarginPx)
                } else {
                    (anchor.bottom.roundToInt() + anchorGapPx)
                        .coerceAtMost((containerHeightPx - menuHeightPx - edgeMarginPx).coerceAtLeast(edgeMarginPx))
                }
            } else {
                0
            }

            AnimatedVisibility(
                visible = visible && displayMenu != null,
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .onSizeChanged { menuHeightPx = it.height },
                enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                    scaleIn(
                        initialScale = 0.88f,
                        transformOrigin = TransformOrigin(1f, if (openAbove) 1f else 0f),
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ),
                exit = fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                    scaleOut(
                        targetScale = 0.90f,
                        transformOrigin = TransformOrigin(1f, if (openAbove) 1f else 0f),
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    ),
            ) {
                displayMenu?.let { menu ->
                    GroupedOverflowMenuContent(
                        actions = menu.actions,
                        useLiveGlass = true,
                        onDismissRequest = { controller.dismiss() },
                    )
                }
            }
        }
    }
}

@Composable
fun GroupedOverflowMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    actions: List<OverflowMenuAction>,
    anchorBoundsInRoot: Rect = Rect.Zero,
) {
    if (actions.isEmpty()) return

    val hostController = LocalOverflowMenuController.current
    if (hostController != null) {
        LaunchedEffect(expanded, actions, anchorBoundsInRoot) {
            if (expanded) {
                hostController.show(
                    anchorBoundsInRoot = anchorBoundsInRoot,
                    actions = actions,
                    onDismiss = onDismissRequest,
                )
            } else if (hostController.activeMenu?.onDismiss == onDismissRequest) {
                hostController.activeMenu = null
            }
        }
        return
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null,
    ) {
        GroupedOverflowMenuContent(
            actions = actions,
            useLiveGlass = false,
            onDismissRequest = onDismissRequest,
        )
    }
}

@Composable
private fun GroupedOverflowMenuContent(
    actions: List<OverflowMenuAction>,
    useLiveGlass: Boolean,
    onDismissRequest: () -> Unit,
) {
    val safeActions = actions.filterNot { it.isDestructive }
    val destructiveActions = actions.filter { it.isDestructive }
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val canSampleGlass = useLiveGlass && liquidGlassEnabled && LocalGlassBackdrop.current != null

    Column(
        modifier = Modifier
            .width(192.dp)
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (safeActions.isNotEmpty()) {
            val groupShape = RoundedCornerShape(20.dp)
            val groupModifier = when {
                canSampleGlass -> {
                    Modifier
                        .fillMaxWidth()
                        .appGlassSurface(
                            shape = groupShape,
                            tint = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.48f),
                            blurRadius = 22.dp,
                        )
                        .border(rememberGlassBarBorderStroke(), groupShape)
                }
                liquidGlassEnabled -> {
                    Modifier
                        .fillMaxWidth()
                        .clip(groupShape)
                        .background(
                            if (isDark) Color(0xD91A1A1F) else Color(0xE6F6F7FA),
                            groupShape,
                        )
                        .border(rememberGlassBarBorderStroke(), groupShape)
                }
                else -> {
                    Modifier
                        .fillMaxWidth()
                        .clip(groupShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, groupShape)
                        .border(
                            0.85.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            groupShape,
                        )
                }
            }
            Column(
                modifier = groupModifier.padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                safeActions.forEach { action ->
                    OverflowMenuRow(
                        action = action,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        rowShape = RoundedCornerShape(14.dp),
                        fontWeight = FontWeight.Medium,
                        onDismissRequest = onDismissRequest,
                    )
                }
            }
        }

        if (destructiveActions.isNotEmpty()) {
            val groupShape = RoundedCornerShape(18.dp)
            val destructiveTint = if (isDark) Color(0xFFFF6B68) else DestructiveRed
            val groupModifier = when {
                canSampleGlass -> {
                    Modifier
                        .fillMaxWidth()
                        .appGlassSurface(
                            shape = groupShape,
                            tint = DestructiveRed.copy(alpha = if (isDark) 0.22f else 0.14f),
                            blurRadius = 22.dp,
                        )
                        .border(
                            width = 0.75.dp,
                            color = DestructiveRed.copy(alpha = 0.36f),
                            shape = groupShape,
                        )
                }
                liquidGlassEnabled -> {
                    Modifier
                        .fillMaxWidth()
                        .clip(groupShape)
                        .background(
                            if (isDark) Color(0xD9321818) else DestructiveRed.copy(alpha = 0.14f),
                            groupShape,
                        )
                        .border(
                            width = 0.75.dp,
                            color = DestructiveRed.copy(alpha = 0.34f),
                            shape = groupShape,
                        )
                }
                else -> {
                    Modifier
                        .fillMaxWidth()
                        .clip(groupShape)
                        .background(
                            if (isDark) Color(0xFF2B1717) else DestructiveRed.copy(alpha = 0.10f),
                            groupShape,
                        )
                        .border(
                            0.85.dp,
                            DestructiveRed.copy(alpha = 0.28f),
                            groupShape,
                        )
                }
            }
            Column(
                modifier = groupModifier.padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                destructiveActions.forEach { action ->
                    OverflowMenuRow(
                        action = action,
                        contentColor = destructiveTint,
                        iconColor = destructiveTint,
                        rowShape = RoundedCornerShape(12.dp),
                        fontWeight = FontWeight.SemiBold,
                        onDismissRequest = onDismissRequest,
                    )
                }
            }
        }
    }
}

@Composable
private fun OverflowMenuRow(
    action: OverflowMenuAction,
    contentColor: Color,
    iconColor: Color,
    rowShape: RoundedCornerShape,
    fontWeight: FontWeight,
    onDismissRequest: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(rowShape)
            .clickable {
                onDismissRequest()
                action.onClick()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = action.icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = fontWeight),
            color = contentColor,
        )
    }
}

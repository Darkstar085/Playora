package com.sipun.playora.settings.screens.appearance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sipun.playora.R
import com.sipun.playora.core.model.ThemeConfig
import com.sipun.playora.core.ui.components.PreferenceIconBox
import com.sipun.playora.core.ui.components.PreferenceSectionCard
import com.sipun.playora.core.ui.theme.AppGlassBottomSheetOverlay
import com.sipun.playora.core.ui.theme.AppGlassSlider
import com.sipun.playora.core.ui.theme.LocalLiquidGlassEnabled
import com.sipun.playora.core.ui.theme.appGlassSurface
import com.sipun.playora.core.ui.theme.rememberGlassBarBorderStroke
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme

@Composable
internal fun AppearanceSectionCard(
    content: @Composable ColumnScope.() -> Unit,
) {
    PreferenceSectionCard(content = content)
}

@Composable
internal fun AppearanceRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PreferenceIconBox(icon = icon)
        Column(
            modifier = Modifier
                .padding(start = 16.dp)
                .weight(1f),
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        trailing?.invoke()
    }
}

private val DiagonalSplitShape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(0f, size.height)
    close()
}

@Composable
internal fun ThemeSelectionDialog(
    themeConfig: ThemeConfig,
    onSelect: (ThemeConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    AppGlassBottomSheetOverlay(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 20.dp),
        ) {
            Text(
                text = stringResource(R.string.theme),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.theme_choose_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ThemePreviewOptionCard(
                    label = stringResource(R.string.theme_device_default),
                    config = ThemeConfig.SYSTEM,
                    selected = themeConfig == ThemeConfig.SYSTEM,
                    onClick = { onSelect(ThemeConfig.SYSTEM) },
                    modifier = Modifier.weight(1f),
                )
                ThemePreviewOptionCard(
                    label = stringResource(R.string.theme_light),
                    config = ThemeConfig.OFF,
                    selected = themeConfig == ThemeConfig.OFF,
                    onClick = { onSelect(ThemeConfig.OFF) },
                    modifier = Modifier.weight(1f),
                )
                ThemePreviewOptionCard(
                    label = stringResource(R.string.theme_dark),
                    config = ThemeConfig.ON,
                    selected = themeConfig == ThemeConfig.ON,
                    onClick = { onSelect(ThemeConfig.ON) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.18f), CircleShape)
                    .border(0.85.dp, primary.copy(alpha = 0.28f), CircleShape)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.done),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = primary,
                )
            }
        }
    }
}

@Composable
private fun ThemePreviewOptionCard(
    label: String,
    config: ThemeConfig,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outerShape = RoundedCornerShape(19.dp)
    val innerShape = RoundedCornerShape(14.dp)
    val primary = MaterialTheme.colorScheme.primary
    val outerBorderColor = if (selected) {
        primary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.72f)
                .clip(outerShape)
                .background(
                    if (selected) primary.copy(alpha = 0.14f) else Color.Transparent,
                    outerShape,
                )
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = outerBorderColor,
                    shape = outerShape,
                )
                .padding(3.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(innerShape)
                    .border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (selected) 0.10f else 0.06f),
                        shape = innerShape,
                    ),
            ) {
                when (config) {
                    ThemeConfig.SYSTEM -> {
                        ThemeMiniUiLayer(
                            isDark = true,
                            accent = primary,
                            modifier = Modifier.fillMaxSize(),
                        )
                        ThemeMiniUiLayer(
                            isDark = false,
                            accent = primary,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(DiagonalSplitShape),
                        )
                    }
                    ThemeConfig.OFF -> {
                        ThemeMiniUiLayer(
                            isDark = false,
                            accent = primary,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    ThemeConfig.ON -> {
                        ThemeMiniUiLayer(
                            isDark = true,
                            accent = primary,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(primary, CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.92f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = if (selected) {
                primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ThemeMiniUiLayer(
    isDark: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val bg = if (isDark) Color(0xFF0E1217) else Color(0xFFF6F8FB)
    val surface = if (isDark) Color(0xFF1A2029) else Color(0xFFFFFFFF)
    val thumbBg = if (isDark) Color(0xFF232B36) else Color(0xFFE6ECF3)
    val barPrimary = if (isDark) Color(0xFF5D6A7B) else Color(0xFF8A97A8)
    val barSecondary = if (isDark) Color(0xFF343D49) else Color(0xFFCBD4DF)
    val hairline = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.05f)

    Box(modifier = modifier.background(bg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 7.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(surface)
                        .border(0.5.dp, hairline, CircleShape),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(surface)
                                .border(0.5.dp, hairline, CircleShape),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(thumbBg)
                    .border(0.5.dp, hairline, RoundedCornerShape(8.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = if (isDark) 0.90f else 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp, vertical = 5.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.12f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(accent),
                    )
                }
            }

            repeat(2) { rowIdx ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(7.dp))
                        .background(surface)
                        .border(0.5.dp, hairline, RoundedCornerShape(7.dp))
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 18.dp, height = 13.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(thumbBg),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (rowIdx == 0) 0.82f else 0.64f)
                                .height(3.5.dp)
                                .clip(CircleShape)
                                .background(barPrimary),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (rowIdx == 0) 0.48f else 0.40f)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(barSecondary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GlassStrengthControl(
    tint: Float,
    onTintChange: (Float) -> Unit,
) {
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    val clampedTint = tint.coerceIn(0f, 1f)
    val accent = MaterialTheme.colorScheme.primary
    val overlayColor = (if (isDark) Color(0xFF12141A) else Color.White).copy(
        alpha = if (isDark) 0.16f + clampedTint * 0.56f else 0.24f + clampedTint * 0.56f,
    )
    val contentColor = if (isDark) Color.White else Color(0xFF0F172A)
    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.52f else 0.90f),
            Color.White.copy(alpha = if (isDark) 0.14f else 0.45f),
        ),
    )
    val percent = (clampedTint * 100f).toInt()
    val spectrumColors = remember {
        listOf(
            Color(0xFF0F172A),
            Color(0xFF3B82F6),
            Color(0xFF06B6D4),
            Color(0xFF22C55E),
            Color(0xFFFACC15),
            Color(0xFFF97316),
            Color(0xFFEC4899),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .clip(RoundedCornerShape(22.dp))
                .drawBehind {
                    drawRect(
                        Brush.horizontalGradient(
                            colors = spectrumColors,
                            startX = 0f,
                            endX = size.width,
                        ),
                    )
                    drawRect(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.18f),
                                Color.Black.copy(alpha = 0.34f),
                            ),
                        ),
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PreviewGlassChip(
                        label = "CC",
                        background = overlayColor,
                        border = rimBrush,
                        contentColor = contentColor,
                    )
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(overlayColor, CircleShape)
                            .border(0.85.dp, rimBrush, CircleShape)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                            maxLines = 1,
                        )
                    }
                    PreviewGlassChip(
                        label = "1X",
                        background = overlayColor,
                        border = rimBrush,
                        contentColor = contentColor,
                    )
                    PreviewGlassChip(
                        label = "SW",
                        background = overlayColor,
                        border = rimBrush,
                        contentColor = contentColor,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(overlayColor, CircleShape)
                        .border(0.85.dp, rimBrush, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${stringResource(R.string.liquid_glass)} · $percent%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor,
                        maxLines = 1,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.glass_strength_clear),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AppGlassSlider(
                value = clampedTint,
                onValueChange = onTintChange,
                valueRange = 0f..1f,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.glass_strength_tinted),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PreviewGlassChip(
    label: String,
    background: Color,
    border: Brush,
    contentColor: Color,
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(background, CircleShape)
            .border(0.85.dp, border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
internal fun CustomColorSelector(
    color: Color,
    onColorChange: (Int) -> Unit,
) {
    val presetColors = remember {
        listOf(
            Color(0xFF2196F3),
            Color(0xFFE92B2B),
            Color(0xFF5E5CE6),
            Color(0xFFAF52DE),
            Color(0xFFFF375F),
            Color(0xFFFF9F0A),
            Color(0xFF30D158),
            Color(0xFF40C8E0),
        )
    }

    val hsv = remember(color) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(color.toArgb(), it) }
    }
    var hue by remember(color) { mutableFloatStateOf(hsv[0]) }

    val hueColors = remember {
        (0..360 step 30).map { Color.hsv(it.toFloat(), 0.78f, 0.92f) }
    }
    val hexLabel = remember(color) {
        String.format("#%06X", 0xFFFFFF and color.toArgb())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = stringResource(R.string.custom_colour),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.custom_colour_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f), CircleShape)
                    .border(0.85.dp, color.copy(alpha = 0.30f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color, CircleShape)
                        .border(0.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                )
                Text(
                    text = hexLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = color,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            presetColors.forEach { preset ->
                val isSelected = color.toArgb() == preset.toArgb()
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(preset.copy(alpha = 0.14f), CircleShape)
                                    .border(2.dp, preset, CircleShape)
                                    .padding(3.dp)
                            } else {
                                Modifier.padding(3.dp)
                            },
                        )
                        .clip(CircleShape)
                        .background(preset, CircleShape)
                        .border(
                            width = 0.85.dp,
                            color = if (isSelected) {
                                Color.White.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                            },
                            shape = CircleShape,
                        )
                        .clickable {
                            val presetHsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(preset.toArgb(), presetHsv)
                            hue = presetHsv[0]
                            onColorChange(preset.toArgb())
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(top = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(hueColors), CircleShape)
                    .border(
                        0.75.dp,
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                        CircleShape,
                    ),
            )
            val sliderState = rememberSliderState(value = hue, trackRange = 0f..360f)
            val thumbInteraction = remember { MutableInteractionSource() }
            val thumbDragged by thumbInteraction.collectIsDraggedAsState()
            val thumbPressed by thumbInteraction.collectIsPressedAsState()
            val thumbActive = thumbDragged || thumbPressed
            val thumbScale by animateFloatAsState(
                targetValue = if (thumbActive) 1.38f else 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                label = "hueThumbScale",
            )
            SideEffect { sliderState.value = hue }
            Slider(
                state = sliderState,
                onValueChange = {
                    hue = it
                    onColorChange(
                        android.graphics.Color.HSVToColor(floatArrayOf(it, 0.78f, 0.92f)),
                    )
                },
                interactionSource = thumbInteraction,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                ),
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .graphicsLayer {
                                scaleX = thumbScale
                                scaleY = thumbScale
                            }
                            .clip(CircleShape)
                            .then(
                                if (LocalLiquidGlassEnabled.current) {
                                    Modifier.appGlassSurface(
                                        shape = CircleShape,
                                        clear = true,
                                        tint = Color.White.copy(alpha = if (thumbActive) 0.44f else 0.78f),
                                        interactive = true,
                                        interactionSource = thumbInteraction,
                                        fallbackBackground = Color.White,
                                    )
                                } else {
                                    Modifier.background(Color.White, CircleShape)
                                },
                            )
                            .border(
                                2.5.dp,
                                Color.White.copy(alpha = if (thumbActive) 0.45f else 1f),
                                CircleShape,
                            )
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(color, CircleShape),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

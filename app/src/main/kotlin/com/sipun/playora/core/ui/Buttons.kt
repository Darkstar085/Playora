package com.sipun.playora.core.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sipun.playora.R
import com.sipun.playora.core.ui.designsystem.AppIcons
import com.sipun.playora.core.ui.theme.ConcentricGlassPill
import com.sipun.playora.core.ui.theme.ConcentricPillStyle

val DestructiveRed = Color(0xFFE53935)

@Composable
fun DoneButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    ConcentricGlassPill(
        onClick = onClick,
        enabled = enabled,
        fillWidth = false,
        outerRadius = 22.dp,
        style = ConcentricPillStyle.PRIMARY,
        modifier = modifier.height(44.dp),
    ) { Text(text = stringResource(R.string.done), style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun CancelButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    ConcentricGlassPill(
        onClick = onClick,
        enabled = enabled,
        fillWidth = false,
        outerRadius = 22.dp,
        style = ConcentricPillStyle.NEUTRAL,
        modifier = modifier.height(44.dp),
    ) { Text(text = stringResource(R.string.cancel), style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun DeleteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String = stringResource(R.string.delete),
) {
    ConcentricGlassPill(
        onClick = onClick,
        enabled = enabled,
        fillWidth = false,
        outerRadius = 22.dp,
        style = ConcentricPillStyle.DESTRUCTIVE,
        modifier = modifier.height(44.dp),
    ) { Text(text = text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun ResetButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String = stringResource(R.string.reset),
) {
    ConcentricGlassPill(
        onClick = onClick,
        enabled = enabled,
        fillWidth = false,
        outerRadius = 22.dp,
        style = ConcentricPillStyle.DESTRUCTIVE,
        modifier = modifier.height(44.dp),
    ) { Text(text = text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun ResetIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = DestructiveRed,
            contentColor = Color.White,
            disabledContainerColor = DestructiveRed.copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.38f),
        ),
    ) {
        Icon(
            imageVector = AppIcons.History,
            contentDescription = contentDescription,
        )
    }
}

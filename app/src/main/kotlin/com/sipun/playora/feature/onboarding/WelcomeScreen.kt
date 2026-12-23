package com.sipun.playora.feature.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.playora.R
import com.sipun.playora.core.ui.designsystem.AppIcons
import com.sipun.playora.core.ui.theme.LocalLiquidGlassEnabled
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(
    onFinish: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val primary = MaterialTheme.colorScheme.primary
    val glassEnabled = LocalLiquidGlassEnabled.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.06f),
                    radius = size.width * 0.9f,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.06f),
                radius = size.width * 0.9f,
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            val compact = maxHeight < 560.dp
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = if (compact) 8.dp else 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (pagerState.currentPage < 2) {
                        OnboardingChip(
                            text = stringResource(R.string.onboarding_skip),
                            glassEnabled = glassEnabled,
                            onClick = onFinish,
                        )
                    } else {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) { page ->
                    when (page) {
                        0 -> WelcomeHeroPage(glassEnabled = glassEnabled, compact = compact)
                        1 -> PlaybackHeroPage(glassEnabled = glassEnabled, compact = compact)
                        else -> PrivacyHeroPage(glassEnabled = glassEnabled, compact = compact)
                    }
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = if (compact) 12.dp else 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PageIndicatorDots(pageCount = 3, currentPage = pagerState.currentPage)
                    Spacer(Modifier.height(if (compact) 12.dp else 20.dp))

                    val buttonText = when (pagerState.currentPage) {
                        0 -> stringResource(R.string.onboarding_get_started)
                        1 -> stringResource(R.string.onboarding_next)
                        else -> stringResource(R.string.onboarding_start_watching)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (compact) 48.dp else 56.dp)
                            .clip(CircleShape)
                            .background(primary.copy(alpha = if (glassEnabled) 0.22f else 0.16f), CircleShape)
                            .border(
                                width = 1.dp,
                                color = primary.copy(alpha = if (glassEnabled) 0.44f else 0.34f),
                                shape = CircleShape,
                            )
                            .clickable {
                                if (pagerState.currentPage < 2) {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                } else {
                                    onFinish()
                                }
                            },
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = buttonText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = primary,
                        )
                        Icon(
                            imageVector = AppIcons.ArrowForward,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeHeroPage(
    glassEnabled: Boolean,
    compact: Boolean,
) {
    val primary = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "welcome_hero")
    val ringScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ring_scale",
    )
    val floatY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_float",
    )

    OnboardingPageContainer(compact = compact) {
        Box(
            modifier = Modifier.size(if (compact) 128.dp else 168.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 118.dp else 154.dp)
                    .graphicsLayer {
                        scaleX = ringScale
                        scaleY = ringScale
                    }
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.14f)),
            )
            Box(
                modifier = Modifier
                    .size(if (compact) 92.dp else 118.dp)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.20f)),
            )
            Box(
                modifier = Modifier
                    .size(if (compact) 74.dp else 94.dp)
                    .graphicsLayer { translationY = floatY }
                    .clip(RoundedCornerShape(if (compact) 22.dp else 28.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(primary, primary.copy(alpha = 0.72f)),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 74.dp else 94.dp),
                )
            }
        }

        Spacer(Modifier.height(if (compact) 14.dp else 24.dp))

        Text(
            text = "Welcome to ${stringResource(R.string.app_name)}",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_welcome_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        Spacer(Modifier.height(20.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OnboardingChip(text = "Offline", glassEnabled = glassEnabled)
            OnboardingChip(text = "PIN Vault", glassEnabled = glassEnabled)
            OnboardingChip(text = stringResource(R.string.onboarding_customizable), glassEnabled = glassEnabled)
        }
    }
}

@Composable
private fun PlaybackHeroPage(
    glassEnabled: Boolean,
    compact: Boolean,
) {
    val primary = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "playback_hero")
    val progress by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "seek_progress",
    )
    val floatY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "player_float",
    )
    val bars = List(5) { idx ->
        transition.animateFloat(
            initialValue = 0.30f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(680 + idx * 110, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "eq_$idx",
        )
    }

    OnboardingPageContainer(compact = compact) {
        val cardShape = RoundedCornerShape(24.dp)
        Column(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .fillMaxWidth()
                .graphicsLayer { translationY = floatY }
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            primary.copy(alpha = 0.22f),
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    ),
                    cardShape,
                )
                .border(1.dp, primary.copy(alpha = 0.30f), cardShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MiniSpecBadge("1080p", Color.White.copy(alpha = 0.10f), MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniSpecBadge("HW+", primary.copy(alpha = 0.22f), primary)
                    MiniSpecBadge("CC", Color.White.copy(alpha = 0.10f), MaterialTheme.colorScheme.onSurface)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Bottom,
            ) {
                bars.forEach { anim ->
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .fillMaxHeight(anim.value)
                            .clip(CircleShape)
                            .background(primary),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(primary),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "12:18",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "24:56",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(if (compact) 16.dp else 26.dp))

        Text(
            text = stringResource(R.string.onboarding_smooth_playback),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_playback_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        Spacer(Modifier.height(18.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("MP4", "MKV", "WEBM", "AVI", "MOV", stringResource(R.string.onboarding_and_more))
                .forEach { OnboardingChip(text = it, glassEnabled = glassEnabled) }
        }
    }
}

@Composable
private fun PrivacyHeroPage(
    glassEnabled: Boolean,
    compact: Boolean,
) {
    val primary = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "privacy_hero")
    val ringScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shield_ring",
    )
    val floatY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shield_float",
    )

    OnboardingPageContainer(compact = compact) {
        Box(
            modifier = Modifier.size(if (compact) 120.dp else 148.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .size(if (compact) 112.dp else 140.dp)
                    .graphicsLayer {
                        scaleX = ringScale
                        scaleY = ringScale
                    },
            ) {
                drawCircle(
                    color = primary.copy(alpha = 0.25f),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            Canvas(
                modifier = Modifier
                    .size(width = if (compact) 74.dp else 90.dp, height = if (compact) 88.dp else 108.dp)
                    .graphicsLayer { translationY = floatY },
            ) {
                val shield = Path().apply {
                    moveTo(size.width * 0.5f, size.height * 0.04f)
                    lineTo(size.width * 0.92f, size.height * 0.19f)
                    lineTo(size.width * 0.92f, size.height * 0.46f)
                    cubicTo(
                        size.width * 0.92f, size.height * 0.69f,
                        size.width * 0.74f, size.height * 0.86f,
                        size.width * 0.5f, size.height * 0.96f,
                    )
                    cubicTo(
                        size.width * 0.26f, size.height * 0.86f,
                        size.width * 0.08f, size.height * 0.69f,
                        size.width * 0.08f, size.height * 0.46f,
                    )
                    lineTo(size.width * 0.08f, size.height * 0.19f)
                    close()
                }
                drawPath(
                    path = shield,
                    brush = Brush.linearGradient(listOf(primary, primary.copy(alpha = 0.68f))),
                )
                drawPath(
                    path = shield,
                    color = Color.White.copy(alpha = 0.35f),
                    style = Stroke(width = 2.dp.toPx()),
                )
                val bodyW = size.width * 0.34f
                val bodyH = size.height * 0.22f
                val bodyX = (size.width - bodyW) / 2f
                val bodyY = size.height * 0.44f
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(bodyX, bodyY),
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                drawArc(
                    color = Color.White,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(bodyX + bodyW * 0.18f, bodyY - bodyH * 0.52f),
                    size = Size(bodyW * 0.64f, bodyH * 0.96f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        Spacer(Modifier.height(if (compact) 14.dp else 22.dp))

        Text(
            text = stringResource(R.string.onboarding_private_secure),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_privacy_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        Spacer(Modifier.height(18.dp))

        val cardShape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .fillMaxWidth()
                .clip(cardShape)
                .background(
                    if (glassEnabled) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    cardShape,
                )
                .border(
                    width = 0.85.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    shape = cardShape,
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ChecklistRow(stringResource(R.string.onboarding_check_pin))
            ChecklistRow(stringResource(R.string.onboarding_check_theming))
            ChecklistRow(stringResource(R.string.onboarding_vault_tip_desc))
        }
    }
}

@Composable
private fun OnboardingPageContainer(
    compact: Boolean,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(vertical = if (compact) 8.dp else 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        content()
    }
}

@Composable
private fun ChecklistRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = AppIcons.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun OnboardingChip(
    text: String,
    glassEnabled: Boolean,
    onClick: (() -> Unit)? = null,
) {
    val modifier = Modifier
        .clip(CircleShape)
        .background(
            if (glassEnabled) {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            CircleShape,
        )
        .border(
            width = 0.75.dp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
            shape = CircleShape,
        )
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(horizontal = 12.dp, vertical = 6.dp)

    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}

@Composable
private fun MiniSpecBadge(
    text: String,
    bg: Color,
    fg: Color,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = fg,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    )
}

@Composable
private fun PageIndicatorDots(
    pageCount: Int,
    currentPage: Int,
) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (selected) 24.dp else 7.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "dot_width",
            )
            Box(
                modifier = Modifier
                    .height(7.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(
                        if (selected) primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f),
                    ),
            )
        }
    }
}

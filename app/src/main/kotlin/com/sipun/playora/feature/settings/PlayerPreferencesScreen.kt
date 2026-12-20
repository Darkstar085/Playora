package com.sipun.playora.settings.screens.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sipun.playora.R
import com.sipun.playora.core.common.extensions.isPipFeatureSupported
import com.sipun.playora.core.ui.components.AppBackButton
import com.sipun.playora.core.ui.components.AppTopAppBar
import com.sipun.playora.core.ui.components.ClickablePreferenceItem
import com.sipun.playora.core.ui.components.ListSectionTitle
import com.sipun.playora.core.ui.components.PreferenceSectionCard
import com.sipun.playora.core.ui.components.PreferenceSwitch
import com.sipun.playora.core.ui.designsystem.AppIcons
import com.sipun.playora.core.ui.theme.AppGlassBackdropBox
import com.sipun.playora.core.ui.theme.LocalGlassBackdrop
import com.sipun.playora.core.ui.theme.LocalLiquidGlassEnabled
import com.sipun.playora.settings.composables.MultiLanguageSelectionBottomSheet
import com.sipun.playora.settings.composables.ResumeSelectionBottomSheet
import com.sipun.playora.settings.utils.LocalesHelper
import io.github.itshedimisawi.vitro.rememberGlassBackdrop

@Composable
fun PlayerPreferencesScreen(viewModel: PlayerPreferencesViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    PlayerPreferencesScreenContent(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
private fun PlayerPreferencesScreenContent(
    state: PlayerPreferencesUiState,
    onAction: (PlayerPreferencesUiEvent) -> Unit,
) {
    val languages = remember {
        listOf(
            element = Pair(
                first = "None",
                second = "",
            ),
        ) + LocalesHelper.getAvailableLocales()
    }
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val backdrop = rememberGlassBackdrop()
    val containerColor = if (liquidGlassEnabled) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    CompositionLocalProvider(
        LocalGlassBackdrop provides if (liquidGlassEnabled) backdrop else null,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    AppTopAppBar(
                        title = stringResource(id = R.string.player_name),
                        navigationIcon = {
                            AppBackButton(onClick = { onAction(PlayerPreferencesUiEvent.NavigateUp) })
                        },
                    )
                },
                containerColor = containerColor,
            ) { innerPadding ->
                AppGlassBackdropBox(
                    backdrop = backdrop,
                    enabled = liquidGlassEnabled,
                    pageColor = containerColor,
                    topPadding = innerPadding.calculateTopPadding(),
                    bottomPadding = innerPadding.calculateBottomPadding(),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(state = rememberScrollState())
                            .padding(paddingValues = innerPadding),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        ) {
                            ListSectionTitle(text = stringResource(id = R.string.playback))
                            PreferenceSectionCard {
                                ClickablePreferenceItem(
                                    title = stringResource(id = R.string.resume),
                                    description = stringResource(id = R.string.resume_description),
                                    icon = AppIcons.Resume,
                                    onClick = {
                                        onAction(
                                            PlayerPreferencesUiEvent.ShowDialog(
                                                value = PlayerPreferenceDialog.ResumeDialog,
                                            ),
                                        )
                                    },
                                    isFirstItem = true,
                                )
                                PreferenceSwitch(
                                    title = stringResource(id = R.string.autoplay_settings),
                                    description = stringResource(
                                        id = R.string.autoplay_settings_description,
                                    ),
                                    icon = AppIcons.Player,
                                    isChecked = state.preferences.autoplay,
                                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleAutoplay) },
                                )
                                if (LocalContext.current.isPipFeatureSupported) {
                                    PreferenceSwitch(
                                        title = stringResource(id = R.string.pip_settings),
                                        description = stringResource(
                                            id = R.string.pip_settings_description,
                                        ),
                                        icon = AppIcons.Pip,
                                        isChecked = state.preferences.autoPip,
                                        onClick = { onAction(PlayerPreferencesUiEvent.ToggleAutoPip) },
                                    )
                                }
                                PreferenceSwitch(
                                    title = stringResource(id = R.string.background_play),
                                    description = stringResource(
                                        id = R.string.background_play_description,
                                    ),
                                    icon = AppIcons.Headset,
                                    isChecked = state.preferences.autoBackgroundPlay,
                                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleAutoBackgroundPlay) },
                                    isLastItem = true,
                                )
                            }

                            ListSectionTitle(text = stringResource(id = R.string.audio))
                            PreferenceSectionCard {
                                ClickablePreferenceItem(
                                    title = stringResource(id = R.string.preferred_audio_lang),
                                    description =
                                        LocalesHelper.getLocaleDisplayLanguages(
                                            state.preferences.preferredAudioLanguage,
                                        )
                                            .takeIf { it.isNotBlank() }
                                            ?: stringResource(R.string.preferred_audio_lang_description),
                                    icon = AppIcons.Language,
                                    onClick = {
                                        onAction(
                                            PlayerPreferencesUiEvent.ShowDialog(
                                                value = PlayerPreferenceDialog.AudioLanguageDialog,
                                            ),
                                        )
                                    },
                                    isFirstItem = true,
                                )
                                PreferenceSwitch(
                                    title = stringResource(id = R.string.volume_boost),
                                    description = stringResource(id = R.string.volume_boost_desc),
                                    icon = AppIcons.VolumeUp,
                                    isChecked = state.preferences.enableVolumeBoost,
                                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleVolumeBoost) },
                                    isLastItem = true,
                                )
                            }
                        }
                    }
                }
            }

            state.showDialog?.let { showDialog ->
                when (showDialog) {
                    PlayerPreferenceDialog.ResumeDialog -> {
                        ResumeSelectionBottomSheet(
                            selected = state.preferences.resume,
                            onApply = {
                                onAction(
                                    PlayerPreferencesUiEvent.UpdatePlaybackResume(resume = it),
                                )
                                onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                            },
                            onDismiss = {
                                onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                            },
                        )
                    }

                    PlayerPreferenceDialog.AudioLanguageDialog -> {
                        MultiLanguageSelectionBottomSheet(
                            title = stringResource(id = R.string.preferred_audio_lang),
                            subtitle = stringResource(id = R.string.preferred_audio_lang_desc),
                            languages = languages,
                            selectedLanguages = state.preferences.preferredAudioLanguages,
                            onApply = { selectedList ->
                                onAction(
                                    PlayerPreferencesUiEvent.UpdateAudioLanguage(
                                        selectedList.joinToString(","),
                                    ),
                                )
                                onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                            },
                            onDismiss = {
                                onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                            },
                        )
                    }
                }
            }
        }
    }
}

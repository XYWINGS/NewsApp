package com.example.newsapp.presentation.screen.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.entity.Interval
import com.example.newsapp.domain.entity.Language
import com.example.newsapp.domain.usecase.settings.GetSettingsUseCase
import com.example.newsapp.domain.usecase.settings.SetUpdateOverWifiOnlyUseCase
import com.example.newsapp.domain.usecase.settings.UpdateIntervalUseCase
import com.example.newsapp.domain.usecase.settings.UpdateLanguageUseCase
import com.example.newsapp.domain.usecase.settings.UpdateNotificationStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    getSettingsUseCase: GetSettingsUseCase,
    private val setUpdateOverWifiOnlyUseCase: SetUpdateOverWifiOnlyUseCase,
    private val updateIntervalUseCase: UpdateIntervalUseCase,
    private val updateNotificationStatus: UpdateNotificationStatusUseCase,
    private val updateLanguageUseCase: UpdateLanguageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<SettingsState>(
        SettingsState.Initial
    )

    val state = _state.asStateFlow()

    init {
        getSettingsUseCase()
            .onEach { settings ->
                _state.value = SettingsState.Configuration(
                    language = settings.language,
                    interval = settings.interval,
                    wifiOnly = settings.updateOverWifiOnly,
                    notificationEnabled = settings.notificationsEnabled
                )
            }
            .launchIn(viewModelScope)
    }

    fun processCommands(command: SettingsCommand) {
        viewModelScope.launch {
            when (command) {
                is SettingsCommand.SelectInterval -> {
                    updateIntervalUseCase(command.interval)
                }

                is SettingsCommand.SelectLanguage -> {
                    updateLanguageUseCase(command.language)
                }

                is SettingsCommand.SetNotificationEnabled -> {
                    updateNotificationStatus(command.enabled)
                }

                is SettingsCommand.SetWifiOnly -> {
                    setUpdateOverWifiOnlyUseCase(command.enabled)
                }
            }

        }
    }
}

sealed interface SettingsCommand {
    data class SelectLanguage(val language: Language) : SettingsCommand
    data class SelectInterval(val interval: Interval) : SettingsCommand
    data class SetNotificationEnabled(val enabled: Boolean) : SettingsCommand
    data class SetWifiOnly(val enabled: Boolean) : SettingsCommand
}

sealed interface SettingsState {
    data object Initial : SettingsState

    data class Configuration(
        val language: Language,
        val interval: Interval,
        val wifiOnly: Boolean,
        val notificationEnabled: Boolean,
        val languages: List<Language> = Language.entries,
        val intervals: List<Interval> = Interval.entries
    ) : SettingsState
}

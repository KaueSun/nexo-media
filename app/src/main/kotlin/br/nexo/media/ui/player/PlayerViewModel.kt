package br.nexo.media.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.nexo.media.domain.PlaybackDecision
import br.nexo.media.domain.PlaybackService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PlayerUiState {
    data object Preparing : PlayerUiState
    data class Ready(val uri: String, val mimeType: String?) : PlayerUiState
    data class OpenApp(val uri: String) : PlayerUiState
    data class Failed(val message: String) : PlayerUiState
}

class PlayerViewModel(
    private val providerId: String,
    private val offerId: String,
    private val service: PlaybackService,
) : ViewModel() {
    private val _state = MutableStateFlow<PlayerUiState>(PlayerUiState.Preparing)
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    init { prepare() }

    fun prepare() {
        _state.value = PlayerUiState.Preparing
        viewModelScope.launch {
            _state.value = when (val d = service.prepare(providerId, offerId)) {
                is PlaybackDecision.Ready -> PlayerUiState.Ready(d.uri, d.mimeType)
                is PlaybackDecision.OpenApp -> PlayerUiState.OpenApp(d.uri)
                is PlaybackDecision.Unavailable -> PlayerUiState.Failed(d.message)
                is PlaybackDecision.Blocked -> PlayerUiState.Failed(d.message)
            }
        }
    }
}

package br.nexo.media.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.nexo.media.domain.DetailsContent
import br.nexo.media.domain.DetailsResult
import br.nexo.media.domain.DetailsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data class Error(val message: String) : DetailsUiState
    data class Content(val content: DetailsContent) : DetailsUiState
}

class DetailsViewModel(private val catalogId: String, private val useCase: DetailsUseCase) : ViewModel() {
    private val _state = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val state: StateFlow<DetailsUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.value = DetailsUiState.Loading
        viewModelScope.launch {
            _state.value = when (val r = useCase.load(catalogId)) {
                is DetailsResult.Loaded -> DetailsUiState.Content(r.content)
                is DetailsResult.Failed -> DetailsUiState.Error(r.message)
            }
        }
    }
}

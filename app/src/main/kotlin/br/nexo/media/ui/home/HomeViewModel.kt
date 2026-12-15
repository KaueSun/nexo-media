package br.nexo.media.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.nexo.media.domain.CatalogResult
import br.nexo.media.domain.CatalogRow
import br.nexo.media.domain.HomeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Error(val message: String) : HomeUiState
    data class Content(val rows: List<CatalogRow>, val fromCache: Boolean) : HomeUiState
}

class HomeViewModel(private val useCase: HomeUseCase) : ViewModel() {
    private val _state = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.value = HomeUiState.Loading
        viewModelScope.launch {
            _state.value = when (val r = useCase.load()) {
                is CatalogResult.Success -> HomeUiState.Content(r.value.rows, r.fromCache)
                is CatalogResult.Failure -> HomeUiState.Error(r.message)
            }
        }
    }
}

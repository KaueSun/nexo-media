package br.nexo.media.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.nexo.media.domain.SearchState
import br.nexo.media.domain.SearchUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SearchViewModel(useCase: SearchUseCase) : ViewModel() {
    val query = MutableStateFlow("")

    /** Debounce + cancelamento da consulta anterior ficam no domínio (testado: T07). */
    val state: StateFlow<SearchState> =
        useCase.observe(query).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchState.Idle)
}

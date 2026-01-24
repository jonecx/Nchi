package com.walia.nchi.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.walia.nchi.di.IoDispatcher
import com.walia.nchi.graphql.GetContinentsQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ContinentsUiState {
    data object Loading : ContinentsUiState
    data class Success(val continents: List<GetContinentsQuery.Continent>) : ContinentsUiState
    data object Empty : ContinentsUiState
    data object Error : ContinentsUiState
}

@HiltViewModel
class ContinentsViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContinentsUiState>(ContinentsUiState.Loading)
    val uiState: StateFlow<ContinentsUiState> = _uiState.asStateFlow()

    init {
        loadContinents()
    }

    private fun loadContinents() {
        viewModelScope.launch(ioDispatcher) {
            try {
                val response = apolloClient.query(GetContinentsQuery()).execute()
                val continents = response.data?.continents ?: emptyList()
                _uiState.value = if (continents.isEmpty()) {
                    ContinentsUiState.Empty
                } else {
                    ContinentsUiState.Success(continents = continents)
                }
            } catch (e: Exception) {
                _uiState.value = ContinentsUiState.Error
            }
        }
    }
}

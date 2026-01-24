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
                _uiState.value = ContinentsUiState.Success(
                    continents = response.data?.continents ?: emptyList(),
                )
            } catch (e: Exception) {
                android.util.Log.e("ContinentsViewModel", "Failed to load continents", e)
                _uiState.value = ContinentsUiState.Error
            }
        }
    }
}

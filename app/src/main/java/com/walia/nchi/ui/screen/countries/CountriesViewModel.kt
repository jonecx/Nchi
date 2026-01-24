package com.walia.nchi.ui.screen.countries

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.walia.nchi.di.IoDispatcher
import com.walia.nchi.graphql.GetCountriesByContinentQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CountriesUiState {
    data object Loading : CountriesUiState
    data class Success(
        val continentName: String,
        val countries: List<GetCountriesByContinentQuery.Country>,
    ) : CountriesUiState
    data class Empty(val continentName: String) : CountriesUiState
    data object Error : CountriesUiState
}

@HiltViewModel
class CountriesViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val continentCode: String = checkNotNull(savedStateHandle["continentCode"])

    private val _uiState = MutableStateFlow<CountriesUiState>(CountriesUiState.Loading)
    val uiState: StateFlow<CountriesUiState> = _uiState.asStateFlow()

    init {
        loadCountries()
    }

    private fun loadCountries() {
        viewModelScope.launch(ioDispatcher) {
            try {
                val response = apolloClient.query(
                    GetCountriesByContinentQuery(continentCode),
                ).execute()
                val continent = response.data?.continent
                val countries = continent?.countries ?: emptyList()
                _uiState.value = if (countries.isEmpty()) {
                    CountriesUiState.Empty(continentName = continent?.name ?: "")
                } else {
                    CountriesUiState.Success(
                        continentName = continent?.name ?: "",
                        countries = countries,
                    )
                }
            } catch (e: Exception) {
                _uiState.value = CountriesUiState.Error
            }
        }
    }
}

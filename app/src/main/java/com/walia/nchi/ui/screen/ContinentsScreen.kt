package com.walia.nchi.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.walia.nchi.R
import com.walia.nchi.graphql.GetContinentsQuery
import com.walia.nchi.ui.component.ContinentBlock
import com.walia.nchi.ui.component.EmptyView
import com.walia.nchi.utils.wrapContinentName

@Composable
fun ContinentsScreen(
    onContinentClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ContinentsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        when (val state = uiState) {
            is ContinentsUiState.Loading -> {
                val loadingDescription = stringResource(R.string.loading_description)
                CircularProgressIndicator(
                    modifier = Modifier.semantics { contentDescription = loadingDescription },
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            is ContinentsUiState.Error -> Text(
                text = stringResource(R.string.unknown_error),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyLarge,
            )
            is ContinentsUiState.Empty -> EmptyView(
                message = stringResource(R.string.empty_continents),
            )
            is ContinentsUiState.Success -> ContinentsGrid(
                continents = state.continents,
                onContinentClick = onContinentClick,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContinentsGrid(
    continents: List<GetContinentsQuery.Continent>,
    onContinentClick: (String) -> Unit,
) {
    val sortedContinents = continents.sortedBy { it.code }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = 4,
        ) {
            sortedContinents.forEach { continent ->
                ContinentBlock(
                    onContinentBlockClicked = { onContinentClick(continent.code) },
                    name = continent.name.wrapContinentName(),
                    modifier = Modifier.width(120.dp),
                )
            }
        }
    }
}

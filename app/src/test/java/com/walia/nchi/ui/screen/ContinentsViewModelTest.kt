package com.walia.nchi.ui.screen

import app.cash.turbine.test
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.walia.nchi.graphql.GetContinentsQuery
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ContinentsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private fun createMockApolloClient(
        response: ApolloResponse<GetContinentsQuery.Data>? = null,
        exception: Exception? = null,
    ): ApolloClient {
        val mockApolloClient = mockk<ApolloClient>(relaxed = true)
        val mockQueryCall = mockk<com.apollographql.apollo.ApolloCall<GetContinentsQuery.Data>>(relaxed = true)

        if (exception != null) {
            coEvery { mockQueryCall.execute() } throws exception
        } else if (response != null) {
            coEvery { mockQueryCall.execute() } returns response
        }
        every { mockApolloClient.query(any<GetContinentsQuery>()) } returns mockQueryCall

        return mockApolloClient
    }

    private fun createMockResponse(continents: List<GetContinentsQuery.Continent>): ApolloResponse<GetContinentsQuery.Data> {
        return ApolloResponse.Builder(
            operation = GetContinentsQuery(),
            requestUuid = UUID.randomUUID(),
        ).data(GetContinentsQuery.Data(continents)).build()
    }

    @Test
    fun `initial state is loading`() = runTest(testDispatcher) {
        val mockApolloClient = createMockApolloClient(
            response = createMockResponse(emptyList()),
        )

        val viewModel = ContinentsViewModel(mockApolloClient, testDispatcher)

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertTrue(initialState is ContinentsUiState.Loading)

            testDispatcher.scheduler.advanceUntilIdle()

            val loadedState = awaitItem()
            assertTrue(loadedState is ContinentsUiState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `successful fetch updates state with continents`() = runTest(testDispatcher) {
        val fakeContinents = listOf(
            GetContinentsQuery.Continent("AF", "Africa"),
            GetContinentsQuery.Continent("EU", "Europe"),
        )
        val mockApolloClient = createMockApolloClient(
            response = createMockResponse(fakeContinents),
        )

        val viewModel = ContinentsViewModel(mockApolloClient, testDispatcher)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is ContinentsUiState.Success)
            val successState = state as ContinentsUiState.Success
            assertEquals(2, successState.continents.size)
            assertEquals("Africa", successState.continents[0].name)
            assertEquals("Europe", successState.continents[1].name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `failed fetch updates state with error`() = runTest(testDispatcher) {
        val mockApolloClient = createMockApolloClient(
            exception = RuntimeException("Network error"),
        )

        val viewModel = ContinentsViewModel(mockApolloClient, testDispatcher)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is ContinentsUiState.Error)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

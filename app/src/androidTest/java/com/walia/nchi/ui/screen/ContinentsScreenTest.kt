package com.walia.nchi.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.walia.nchi.graphql.GetContinentsQuery
import com.walia.nchi.ui.theme.NchiTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class ContinentsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeContinents = listOf(
        GetContinentsQuery.Continent("AF", "Africa"),
        GetContinentsQuery.Continent("AN", "Antarctica"),
        GetContinentsQuery.Continent("AS", "Asia"),
        GetContinentsQuery.Continent("EU", "Europe"),
        GetContinentsQuery.Continent("NA", "North America"),
        GetContinentsQuery.Continent("OC", "Oceania"),
        GetContinentsQuery.Continent("SA", "South America"),
    )

    private fun setScreenWithState(state: ContinentsUiState) {
        val mockViewModel = mockk<ContinentsViewModel>(relaxed = true)
        every { mockViewModel.uiState } returns MutableStateFlow(state)

        composeTestRule.setContent {
            NchiTheme {
                ContinentsScreen(
                    onContinentClick = {},
                    viewModel = mockViewModel,
                )
            }
        }
    }

    @Test
    fun displaysLoadingIndicator() {
        setScreenWithState(ContinentsUiState.Loading)

        composeTestRule.onNodeWithContentDescription("Loading").assertIsDisplayed()
    }

    @Test
    fun displaysErrorMessage() {
        setScreenWithState(ContinentsUiState.Error)

        composeTestRule.onNodeWithText("Unknown error occurred").assertIsDisplayed()
    }

    @Test
    fun displaysContinents() {
        setScreenWithState(ContinentsUiState.Success(fakeContinents))

        composeTestRule.onNodeWithText("Africa").assertIsDisplayed()
        composeTestRule.onNodeWithText("Europe").assertIsDisplayed()
    }

    @Test
    fun displaysAllSevenContinents() {
        setScreenWithState(ContinentsUiState.Success(fakeContinents))

        composeTestRule.onNodeWithText("Africa").assertIsDisplayed()
        composeTestRule.onNodeWithText("Antarctica").assertIsDisplayed()
        composeTestRule.onNodeWithText("Asia").assertIsDisplayed()
        composeTestRule.onNodeWithText("Europe").assertIsDisplayed()
        composeTestRule.onNodeWithText("Oceania").assertIsDisplayed()
        composeTestRule.onNodeWithText("North\nAmerica").assertIsDisplayed()
        composeTestRule.onNodeWithText("South\nAmerica").assertIsDisplayed()
    }
}

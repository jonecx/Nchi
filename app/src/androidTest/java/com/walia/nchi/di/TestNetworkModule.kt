package com.walia.nchi.di

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.api.Query
import com.walia.nchi.graphql.GetContinentsQuery
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [NetworkModule::class],
)
object TestNetworkModule {

    private val fakeContinents = listOf(
        GetContinentsQuery.Continent("AF", "Africa"),
        GetContinentsQuery.Continent("AN", "Antarctica"),
        GetContinentsQuery.Continent("AS", "Asia"),
        GetContinentsQuery.Continent("EU", "Europe"),
        GetContinentsQuery.Continent("NA", "North America"),
        GetContinentsQuery.Continent("OC", "Oceania"),
        GetContinentsQuery.Continent("SA", "South America"),
    )

    @Provides
    @Singleton
    fun provideMockApolloClient(): ApolloClient {
        val mockApolloClient = mockk<ApolloClient>(relaxed = true)
        val mockQueryCall = mockk<com.apollographql.apollo.ApolloCall<GetContinentsQuery.Data>>(relaxed = true)
        val mockResponse = mockk<ApolloResponse<GetContinentsQuery.Data>>()

        every { mockResponse.data } returns GetContinentsQuery.Data(fakeContinents)
        coEvery { mockQueryCall.execute() } returns mockResponse
        every { mockApolloClient.query(any<GetContinentsQuery>()) } returns mockQueryCall

        return mockApolloClient
    }
}

package com.walia.nchi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.walia.nchi.ui.screen.ContinentsScreen
import com.walia.nchi.ui.screen.countries.CountriesScreen
import com.walia.nchi.ui.theme.NchiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NchiTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "continents",
                        modifier = Modifier.padding(innerPadding),
                    ) {
                        composable("continents") {
                            ContinentsScreen(
                                onContinentClick = { code ->
                                    navController.navigate("countries/$code")
                                },
                            )
                        }
                        composable("countries/{continentCode}") {
                            CountriesScreen()
                        }
                    }
                }
            }
        }
    }
}

package com.walia.nchi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.walia.nchi.ui.screen.ContinentsScreen
import com.walia.nchi.ui.theme.NchiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NchiTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ContinentsScreen(
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

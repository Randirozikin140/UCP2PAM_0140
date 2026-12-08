package com.example.ternaku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.ternaku.ui.navigation.AppNavGraph
import com.example.ternaku.ui.navigation.Screen
import com.example.ternaku.ui.theme.TernakKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakKuApp).container
        // Halaman awal ditentukan dari status token yang tersimpan
        val startDestination = if (container.tokenManager.isLoggedIn.value) {
            Screen.HewanList.route
        } else {
            Screen.Login.route
        }

        setContent {
            TernakKuTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    val navController = rememberNavController()
                    AppNavGraph(
                        navController = navController,
                        startDestination = startDestination,
                        container = container,
                    )
                }
            }
        }
    }
}

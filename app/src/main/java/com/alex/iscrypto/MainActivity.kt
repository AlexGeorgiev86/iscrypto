package com.alex.iscrypto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.alex.iscrypto.ui.navigation.NavGraph
import com.alex.iscrypto.ui.theme.IsCryptoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IsCryptoTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}


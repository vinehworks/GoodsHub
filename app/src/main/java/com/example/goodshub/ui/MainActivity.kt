package com.example.goodshub.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.goodshub.ui.features.homeScreen.ProductItem
import com.example.goodshub.ui.features.homeScreen.rememberedIcons
import com.example.goodshub.ui.theme.GoodsHubTheme
import dagger.hilt.android.AndroidEntryPoint
import com.example.goodshub.ui.navigation.AppNavigationGraph

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()

            GoodsHubTheme {
                AppNavigationGraph(navController)
            }
        }
    }
}


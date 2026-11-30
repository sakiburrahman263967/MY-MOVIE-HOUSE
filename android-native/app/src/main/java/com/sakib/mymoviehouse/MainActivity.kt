package com.sakib.mymoviehouse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sakib.mymoviehouse.ui.HomeScreen
import com.sakib.mymoviehouse.ui.VideoPlayerScreen
import com.sakib.mymoviehouse.ui.DUMMY_VIDEO_URL
import com.sakib.mymoviehouse.ui.theme.LiquidGlassBackground
import com.sakib.mymoviehouse.ui.theme.LiquidGlassTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LiquidGlassTheme {
                val navController = rememberNavController()
                LiquidGlassBackground(modifier = Modifier.fillMaxSize()) {
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                onMovieClick = {
                                    // Task 3: navigate to VideoPlayerScreen; dummy public media to test ExoPlayer
                                    navController.navigate("player")
                                },
                            )
                        }
                        composable("player") {
                            VideoPlayerScreen(streamUrl = DUMMY_VIDEO_URL, title = "Test stream")
                        }
                    }
                }
            }
        }
    }
}

package com.sakib.mymoviehouse

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sakib.mymoviehouse.data.local.AddonStore
import com.sakib.mymoviehouse.data.repository.HomeRepository
import com.sakib.mymoviehouse.ui.AddonsScreen
import com.sakib.mymoviehouse.ui.DetailScreen
import com.sakib.mymoviehouse.ui.DUMMY_VIDEO_URL
import com.sakib.mymoviehouse.ui.HomeScreen
import com.sakib.mymoviehouse.ui.LiveTvScreen
import com.sakib.mymoviehouse.ui.SearchScreen
import com.sakib.mymoviehouse.ui.SettingsScreen
import com.sakib.mymoviehouse.ui.VideoPlayerScreen
import com.sakib.mymoviehouse.ui.theme.LiquidGlassBackground
import com.sakib.mymoviehouse.ui.theme.LiquidGlassTheme
import com.sakib.mymoviehouse.viewmodel.DetailViewModel
import com.sakib.mymoviehouse.viewmodel.HomeViewModel

private val bottomTabs = listOf(
    Triple("home", "Home", Icons.Filled.Home),
    Triple("search", "Search", Icons.Filled.Search),
    Triple("livetv", "Live TV", Icons.Filled.LiveTv),
    Triple("addons", "Addons", Icons.Filled.Extension),
    Triple("settings", "Settings", Icons.Filled.Settings),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LiquidGlassTheme {
                val context = LocalContext.current
                val addonStore = remember { AddonStore(context.applicationContext) }
                val homeRepo = remember(addonStore) { HomeRepository(addonStore) }
                val homeViewModel = remember(homeRepo) { HomeViewModel(homeRepo) }
                val detailViewModel = remember(homeRepo) { DetailViewModel(homeRepo) }

                val navController = rememberNavController()
                LiquidGlassBackground(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        bottomBar = { LiquidGlassBottomBar(navController) },
                    ) { padding ->
                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            modifier = Modifier.padding(padding),
                        ) {
                            composable("home") { HomeScreen(viewModel = homeViewModel, onMovieClick = { m -> navController.navigate("detail/" + Uri.encode(m.type) + "/" + Uri.encode(m.id)) }) }
                            composable("search") { SearchScreen(onMovieClick = { m -> navController.navigate("detail/" + Uri.encode(m.type) + "/" + Uri.encode(m.id)) }) }
                            composable("livetv") { LiveTvScreen() }
                            composable("addons") { AddonsScreen() }
                            composable("settings") { SettingsScreen() }
                            composable("detail/{type}/{id}") { back ->
                                DetailScreen(
                                    type = back.arguments?.getString("type") ?: "movie",
                                    id = Uri.decode(back.arguments?.getString("id") ?: ""),
                                    viewModel = detailViewModel,
                                    onPlay = { url -> navController.navigate("player?url=" + Uri.encode(url)) },
                                )
                            }
                            composable(
                                route = "player?url={url}",
                                arguments = listOf(navArgument("url") { type = NavType.StringType; nullable = true; defaultValue = DUMMY_VIDEO_URL }),
                            ) { back ->
                                val url = Uri.decode(back.arguments?.getString("url") ?: DUMMY_VIDEO_URL)
                                VideoPlayerScreen(
                                    streamUrl = if (url.isBlank()) DUMMY_VIDEO_URL else url,
                                    id = url,
                                    title = "Playing",
                                    onClose = { navController.popBackStack() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Liquid Glass bottom navigation. */
@Composable
fun LiquidGlassBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
        bottomTabs.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icon, contentDescription = label, tint = if (selected) Color.White else Color.White.copy(alpha = 0.6f)) },
                label = { Text(label, color = if (selected) Color.White else Color.White.copy(alpha = 0.6f)) },
            )
        }
    }
}

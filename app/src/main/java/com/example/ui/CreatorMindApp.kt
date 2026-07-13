package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.MyApplicationTheme

@Composable
fun CreatorMindApp() {
    val viewModel: MainViewModel = viewModel()
    val profileState by viewModel.creatorProfile.collectAsState()
    val navController = rememberNavController()

    MyApplicationTheme {
        val profile = profileState

        if (profile == null) {
            // Await initial loading
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CyberGreen)
            }
        } else {
            val startDestination = if (profile.isCompleted) "dashboard" else "onboarding"

            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable("onboarding") {
                    OnboardingScreen(
                        viewModel = viewModel,
                        onComplete = {
                            navController.navigate("dashboard") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                    )
                }

                composable("dashboard") {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToWorkspace = { navController.navigate("workspace_detail") },
                        onNavigateToVault = { navController.navigate("vault") },
                        onNavigateToBrandKit = { navController.navigate("brand_kit") },
                        onNavigateToTrends = { navController.navigate("trends") },
                        onNavigateToAnalytics = { navController.navigate("analytics") },
                        onNavigateToCopyrightShield = { navController.navigate("copyright_shield") },
                        onNavigateToMediaVault = { navController.navigate("media_vault") },
                        onReboard = { navController.navigate("onboarding") }
                    )
                }

                composable("workspace_detail") {
                    IdeaDetailScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable("vault") {
                    IdeaVaultScreen(
                        viewModel = viewModel,
                        onNavigateToWorkspace = { navController.navigate("workspace_detail") },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable("brand_kit") {
                    BrandKitScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable("trends") {
                    TrendFinderScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable("analytics") {
                    AnalyticsScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable("copyright_shield") {
                    CopyrightShieldScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable("media_vault") {
                    MediaVaultScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

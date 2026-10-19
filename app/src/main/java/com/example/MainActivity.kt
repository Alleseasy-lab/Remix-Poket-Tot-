package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.BabyViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BabyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val state by viewModel.uiState.collectAsState()

                    val startDestination = "start"

                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("start") {
                            StartGatewayScreen(viewModel = viewModel) {
                                val nextScreen = if (state.isWakingUp) "wakeup" else "care"
                                navController.navigate(nextScreen) {
                                    popUpTo("start") { inclusive = true }
                                }
                            }
                        }
                        composable("wakeup") {
                            WakeUpScreen(viewModel = viewModel) {
                                navController.navigate("care") {
                                    popUpTo("wakeup") { inclusive = true }
                                }
                            }
                        }
                        composable("care") {
                            MainCareScreen(
                                viewModel = viewModel,
                                onNavigateToShop = { navController.navigate("shop") },
                                onNavigateToHairdresser = { navController.navigate("hairdresser") },
                                onNavigateToKinderzimmer = { navController.navigate("kinderzimmer") },
                                onNavigateToSchool = { navController.navigate("kindergarten_school") },
                                onNavigateToZoo = { navController.navigate("zoo") },
                                onNavigateToCity = { navController.navigate("city_shopping") },
                                onNavigateToLifeEvents = { navController.navigate("life_events") },
                                onNavigateToPaymentHub = { navController.navigate("payment_hub") }
                            )
                        }
                        composable("shop") {
                            ShopScreen(
                                viewModel = viewModel,
                                onNavigateToPaymentHub = { navController.navigate("payment_hub") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("payment_hub") {
                            PaymentHubScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("hairdresser") {
                            HairdresserScreen(viewModel = viewModel) {
                                navController.popBackStack()
                            }
                        }
                        composable("kinderzimmer") {
                            KinderzimmerScreen(
                                viewModel = viewModel,
                                onNavigateToMiniGames = { navController.navigate("minigames") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("kindergarten_school") {
                            KindergartenSchoolScreen(viewModel = viewModel) {
                                navController.popBackStack()
                            }
                        }
                        composable("zoo") {
                            ZooScreen(viewModel = viewModel) {
                                navController.popBackStack()
                            }
                        }
                        composable("city_shopping") {
                            CityShoppingScreen(viewModel = viewModel) {
                                navController.popBackStack()
                            }
                        }
                        composable("life_events") {
                            LifeEventsScreen(viewModel = viewModel) {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.pec.vasilyeva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pec.vasilyeva.ui.screens.*
import com.pec.vasilyeva.ui.theme.VasilyevaTheme
import com.pec.vasilyeva.ui.viewmodels.StudentViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VasilyevaTheme {
                val navController = rememberNavController()
                val viewModel: StudentViewModel = viewModel()

                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen(viewModel = viewModel) {
                            navController.navigate("profile") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    }
                    composable("profile") {
                        ProfileScreen(
                            viewModel = viewModel,
                            onNavigateToAvatar = { navController.navigate("avatar") },
                            onNavigateToSchedule = { navController.navigate("schedule") },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("profile") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("avatar") {
                        AvatarScreen(viewModel = viewModel) { navController.popBackStack() }
                    }
                    composable("schedule") {
                        ScheduleScreen { navController.popBackStack() }
                    }
                }
            }
        }
    }
}

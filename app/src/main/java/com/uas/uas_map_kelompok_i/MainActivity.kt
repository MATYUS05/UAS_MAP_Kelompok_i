package com.uas.uas_map_kelompok_i

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.uas.uas_map_kelompok_i.ui.screens.HomeScreen
import com.uas.uas_map_kelompok_i.ui.screens.LoginScreen
import com.uas.uas_map_kelompok_i.ui.screens.RegisterScreen
import com.uas.uas_map_kelompok_i.ui.screens.SplashScreen
import com.uas.uas_map_kelompok_i.ui.theme.UAS_MAP_Kelompok_i_theme
import com.uas.uas_map_kelompok_i.viewmodel.AuthViewModel
import com.uas.uas_map_kelompok_i.viewmodel.PartnerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { }
            )
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            val navController = rememberNavController()
            val authViewModel: AuthViewModel = viewModel()
            val partnerViewModel: PartnerViewModel = viewModel()
            val isDark by authViewModel.isDarkMode.collectAsState()

            authViewModel.initCloudinary(this)
            partnerViewModel.setContext(this)

            UAS_MAP_Kelompok_i_theme(darkTheme = isDark) {
                NavHost(navController = navController, startDestination = "splash") {

                    composable("splash") {
                        SplashScreen(navController, authViewModel)
                    }

                    composable("login") {
                        LoginScreen(navController, authViewModel)
                    }

                    composable("register") {
                        RegisterScreen(navController, authViewModel)
                    }

                    composable("home") {
                        HomeScreen(navController, authViewModel, partnerViewModel)
                    }
                }
            }
        }
    }
}

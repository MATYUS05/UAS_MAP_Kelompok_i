package com.uas.uas_map_kelompok_i.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.uas.uas_map_kelompok_i.ui.components.CurvedBottomBar
import com.uas.uas_map_kelompok_i.viewmodel.AuthViewModel
import com.uas.uas_map_kelompok_i.viewmodel.ForumViewModel
import com.uas.uas_map_kelompok_i.viewmodel.PartnerViewModel

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Schedule : BottomNavItem("schedule", Icons.Default.CalendarToday, "Jadwal")
    object Partner : BottomNavItem("partner", Icons.Default.Group, "Partner")
    object Forum : BottomNavItem("forum", Icons.Default.Forum, "Forum")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Profil")
}

@Composable
fun HomeScreen(
    rootNavController: NavController,
    authViewModel: AuthViewModel,
    partnerViewModel: PartnerViewModel,
    forumViewModel: ForumViewModel = viewModel()
) {
    val homeNavController = rememberNavController()

    val items = listOf(
        BottomNavItem.Schedule,
        BottomNavItem.Partner,
        BottomNavItem.Forum,
        BottomNavItem.Profile
    )

    var selectedItem by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            CurvedBottomBar(
                items = items,
                selectedItem = selectedItem,
                onItemClick = { index ->
                    selectedItem = index
                    homeNavController.navigate(items[index].route) {
                        popUpTo(homeNavController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = homeNavController,
            startDestination = BottomNavItem.Schedule.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Schedule.route) {
                ScheduleScreen()
            }
            composable(BottomNavItem.Partner.route) {
                PartnerScreen(viewModel = partnerViewModel)
            }
            composable(BottomNavItem.Forum.route) {
                ForumScreen(viewModel = forumViewModel)
            }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    navController = rootNavController,
                    viewModel = authViewModel,
                    partnerViewModel = partnerViewModel,
                    forumViewModel = forumViewModel
                )
            }
        }
    }
}
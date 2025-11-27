package com.fit2081.lai_32238436_nutritrack.components

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomMenuBar(navController: NavHostController) {
    // Screens reachable by bottom nav bar
    val items = listOf(
        "home",
        "insights",
        "nutricoach",
        "settings"
    )

    // Keep track of current route
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    when (item) {
                        "home" -> Icon(Icons.Outlined.Home, contentDescription = "Home")
                        "insights" -> Icon(Icons.Outlined.Info, contentDescription = "Insights")
                        "nutricoach" -> Icon(Icons.Outlined.Face, contentDescription = "NutriCoach")
                        "settings" -> Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                },
                label = { Text(item) },
                selected = currentRoute == item,
                onClick = {
                    if (currentRoute != item) { // Do nothing if same route selected
                        navController.navigate(item) {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true // Only one instance per route
                        }
                    }
                }
            )
        }
    }
}
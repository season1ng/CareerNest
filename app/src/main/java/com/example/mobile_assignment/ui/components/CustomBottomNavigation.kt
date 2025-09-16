package com.example.mobile_assignment.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(val route: String, val icon: ImageVector, val label: String)

@Composable
fun CustomBottomNavigation(currentRoute: String?, onNavigate: (String) -> Unit) {
    val items = listOf(
        BottomNavItem("applicants", Icons.Default.People, "Applicants"),
        BottomNavItem("chat", Icons.Default.Chat, "Chat"),
        BottomNavItem("jobs", Icons.Default.Business, "Job Management")
    )

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}

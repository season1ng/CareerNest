package com.example.careernest.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository
import com.example.careernest.ui.NavGraph

data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

@Composable
fun BottomNavigationApp(
    navController: NavHostController,
    jobRepository: JobRepository,
    companyRepository: CompanyRepository,
    applicationRepository: ApplicationRepository,
    userRepository: UserRepository
) {
    val items = listOf(
        BottomNavItem("job", Icons.Default.Work, "Jobs"),
        BottomNavItem("chat", Icons.Default.Chat, "Chat"),
        BottomNavItem("profile", Icons.Default.AccountCircle, "Profile")
    )

    // Get current route to determine if we should show navigation bar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val routesWithoutNavBar = listOf(
        "login",
        "signup",
        "forgot_password",
        "employer_dashboard", // Add any employer-specific routes here
        // Add other routes that shouldn't show nav bar (like detailed screens)
        "jobDetail/{jobId}",
        "applicationForm/{jobId}",
        "resume_viewer/{filePath}/{fileName}/{fileType}",
        "job_preferences"
    )

    val shouldShowNavBar = routesWithoutNavBar.none { route ->
        // Handle routes with parameters by checking if current route starts with base route
        when {
            route.contains("{") -> {
                val baseRoute = route.substringBefore("{")
                currentRoute?.startsWith(baseRoute) == true
            }

            else -> currentRoute == route
        }
    }

    if (!shouldShowNavBar) {
        // Don't show navigation bar for these screens
        Box(modifier = Modifier.fillMaxSize()) {
            NavGraph(
                navController = navController,
                jobRepository = jobRepository,
                companyRepository = companyRepository,
                applicationRepository = applicationRepository,
                userRepository = userRepository
            )
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    items.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (currentDestination?.hierarchy?.any { it.route == item.route } == true) {
                                        Color.White
                                    } else {
                                        Color.Gray
                                    }
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    color = if (currentDestination?.hierarchy?.any { it.route == item.route } == true) {
                                        Color.White
                                    } else {
                                        Color.Gray
                                    }
                                )
                            },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = Color.White,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                NavGraph(
                    navController = navController,
                    jobRepository = jobRepository,       // <<--- PASS REPOSITORIES TO NAVGRAPH
                    companyRepository = companyRepository, // <<--- PASS REPOSITORIES TO NAVGRAPH
                    applicationRepository = applicationRepository,
                    userRepository = userRepository
                )
            }
        }
    }
}
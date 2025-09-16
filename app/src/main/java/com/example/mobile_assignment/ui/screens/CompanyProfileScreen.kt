package com.example.mobile_assignment.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mobile_assignment.data.models.Review
import com.example.mobile_assignment.ui.components.MicrosoftLogo
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyProfileScreen(
    navController: NavController,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {}
) {
    LaunchedEffect(Unit) { onBottomBarVisibilityChange(false) }

    var selectedTab by remember { mutableStateOf(0) } // 0 = Profile, 1 = Reviews

    val reviews = remember {
        listOf(
            Review(id = "1", position = "Technical Support Engineer", date = "Jan 2025", rating = 5, comment = "Great workplace but fast-paced."),
            Review(id = "2", position = "Support Engineer", date = "Feb 2025", rating = 4, comment = "Good benefits.")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Company") },
                navigationIcon = {
                    IconButton(onClick = {
                        onBottomBarVisibilityChange(true)
                        navController.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
        ) {
            // 🔹 Company summary stays on top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF3F51B5))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MicrosoftLogo(size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Microsoft", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("3.7 ★ (102 reviews)", color = Color.Yellow)
                    }
                }
            }

            // 🔹 Tabs (middle navigation)
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                ) { Text("Profile", modifier = Modifier.padding(8.dp)) }

                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                ) { Text("Reviews", modifier = Modifier.padding(8.dp)) }
            }

            // 🔹 Content depending on tab
            when (selectedTab) {
                0 -> { // Profile content with scroll
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // Edit Profile Button - positioned under the navigation bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            OutlinedButton(
                                onClick = {
                                    navController.navigate("edit_profile")
                                },
                                modifier = Modifier.wrapContentWidth()
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Edit Profile")
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Text("Company Overview", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("At Microsoft, we believe that technology is a powerful force for good and that meaningful innovation will contribute to a brighter world where everyone has access to the benefits and opportunities created by technology. Come as you are, thrive in an environment that helps you achieve more, and do what you love every day.")

                        Spacer(Modifier.height(16.dp))

                        Text("Industry", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Information & Communication Technology")

                        Spacer(Modifier.height(16.dp))

                        Text("Specialties", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Business Software, Developer Tools, Home & Educational Software, Tablets, Search, Advertising, Servers, Windows Operating System, Windows Applications & Platforms, Smartphones, Cloud Computing, Quantum Computing, Future of Work, Productivity, AI, Artificial Intelligence, Machine Learning, Laptops, Mixed Reality, Virtual Reality, Gaming, Developers, and IT Professional")

                        Spacer(Modifier.height(16.dp))

                        Text("Location: Kuala Lumpur", fontWeight = FontWeight.Medium)
                        Text("Employees: 1,200", fontWeight = FontWeight.Medium)

                        // Add extra space at bottom for better scrolling
                        Spacer(Modifier.height(32.dp))
                    }
                }

                1 -> { // Reviews content - LazyColumn already scrollable
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(reviews) { r ->
                            Card {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(r.position, fontWeight = FontWeight.Bold)
                                        Text(r.date)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row {
                                        repeat(5) { idx ->
                                            val tint = if (idx < r.rating) Color(0xFFFFD700) else Color.Gray
                                            Icon(Icons.Default.Star, contentDescription = null, tint = tint)
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(r.comment)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
package com.example.mobile_assignment.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mobile_assignment.data.models.Review
import com.example.mobile_assignment.ui.components.MicrosoftLogo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(navController: NavController, onBottomBarVisibilityChange: (Boolean) -> Unit) {
    LaunchedEffect(Unit) { onBottomBarVisibilityChange(false) }

    val reviews = remember {
        listOf(
            Review(id = "1", position = "Technical Support Engineer", date = "Jan 2025", rating = 5, comment = "Great workplace but fast-paced."),
            Review(id = "2", position = "Support Engineer", date = "Feb 2025", rating = 4, comment = "Good benefits.")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Latest Reviews") },
                navigationIcon = {
                    IconButton(onClick = {
                        onBottomBarVisibilityChange(true)
                        navController.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                // SOLVED: Use theme colors for the app bar
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
        ) {
            // --- SOLVED: Replaced Box with a theme-aware Surface ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MicrosoftLogo(size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Microsoft", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "3.7 ★ (102 reviews)",
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) // Use a slightly transparent white/black
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reviews, key = { it.id }) { review ->
                    ReviewCard(review = review)
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(review.position, fontWeight = FontWeight.Bold)
                Text(review.date, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Row {
                // --- SOLVED: Use theme colors for the stars ---
                val activeStarColor = MaterialTheme.colorScheme.secondary
                val inactiveStarColor = MaterialTheme.colorScheme.surfaceVariant
                repeat(5) { index ->
                    val tint = if (index < review.rating) activeStarColor else inactiveStarColor
                    Icon(Icons.Default.Star, contentDescription = null, tint = tint)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(review.comment, style = MaterialTheme.typography.bodyMedium)
        }
    }
}


package com.example.mobile_assignment.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MatchedEmployeeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Matched Employees", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text("Here you will see matched employees.")
        Spacer(Modifier.height(16.dp))
        Text(
            text = "This screen will show employee matches based on job requirements. Content will be scrollable as more matches are displayed.",
            style = MaterialTheme.typography.bodyLarge
        )

        // Add extra space at bottom for better scrolling
        Spacer(Modifier.height(32.dp))
    }
}

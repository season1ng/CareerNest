package com.example.mobile_assignment.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ViewApplicationScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Applications", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text("Here you will see job applications.")
        Spacer(Modifier.height(16.dp))
        Text(
            text = "This screen displays detailed information about job applications. Content will be scrollable when application details are added.",
            style = MaterialTheme.typography.bodyLarge
        )

        // Add extra space at bottom for better scrolling
        Spacer(Modifier.height(32.dp))
    }
}
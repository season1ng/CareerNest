package com.example.mobile_assignment.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mobile_assignment.ui.components.FormField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddJobScreen(navController: NavController, onBottomBarVisibilityChange: (Boolean) -> Unit) {
    // hide bottom bar when this screen is composed
    LaunchedEffect(Unit) { onBottomBarVisibilityChange(false) }

    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var jobType by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var benefits by remember { mutableStateOf("") }
    var contactMethod by remember { mutableStateOf("") }
    var locationMap by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Job") },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            FormField("Job Title", title, { title = it })
            Spacer(Modifier.height(8.dp))
            FormField("Company", company, { company = it })
            Spacer(Modifier.height(8.dp))
            FormField("Job Type", jobType, { jobType = it })
            Spacer(Modifier.height(8.dp))
            FormField("Location", location, { location = it })
            Spacer(Modifier.height(8.dp))
            FormField("Description", description, { description = it })
            Spacer(Modifier.height(20.dp))
            FormField("Benefits", benefits, { benefits = it })
            Spacer(Modifier.height(8.dp))
            FormField("Contact Method", contactMethod, { contactMethod = it })
            Spacer(Modifier.height(8.dp))
            FormField("Location (Map)", locationMap, { locationMap = it })
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    // TODO: persist job (e.g., via ViewModel or repository)
                    onBottomBarVisibilityChange(true)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }

            // Add extra space at bottom for better scrolling
            Spacer(Modifier.height(32.dp))
        }
    }
}
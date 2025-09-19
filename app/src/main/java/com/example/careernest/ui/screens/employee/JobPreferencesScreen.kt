package com.example.careernest.ui.screens.employee

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import com.example.careernest.data.model.JobPreferences
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import com.example.careernest.ui.viewmodels.employee.JobPreferencesViewModel

@Composable
fun JobPreferencesScreen(
    navController: NavController,
    jobPreferencesViewModel: JobPreferencesViewModel
) {

    val jobPreferences by jobPreferencesViewModel.jobPreferences.collectAsState()

    var selectedAvailability by rememberSaveable { mutableStateOf("") }
    var selectedWorkTypes by rememberSaveable { mutableStateOf(listOf<String>()) }
    var preferredLocation by rememberSaveable { mutableStateOf("") }
    var selectedSalaryType by rememberSaveable { mutableStateOf("Monthly") }
    var salaryAmount by rememberSaveable { mutableStateOf("") }
    var salaryError by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedClassifications by rememberSaveable { mutableStateOf(listOf<String>()) }

    var availabilityExpanded by remember { mutableStateOf(false) }
    var workTypesExpanded by remember { mutableStateOf(false) }
    var locationsExpanded by remember { mutableStateOf(false) }
    var salaryExpanded by remember { mutableStateOf(false) }
    var classificationsExpanded by remember { mutableStateOf(false) }
    
    // Flag to prevent overriding user input after initial load
    var isInitialized by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(jobPreferences) {
        if (!isInitialized) {
            selectedAvailability = jobPreferences.availability
            selectedWorkTypes = jobPreferences.preferredWorkTypes ?: listOf()
            preferredLocation = jobPreferences.preferredLocations
            selectedSalaryType = jobPreferences.salaryType
            salaryAmount = jobPreferences.salaryExpectation
            selectedClassifications = jobPreferences.classificationsOfInterest ?: listOf()
            isInitialized = true
        }
    }

    val availabilityOptions = listOf("Now", "2 weeks", "4 weeks", "8 weeks", "12+ weeks")
    val workTypeOptions = listOf("Full time", "Part Time", "Contract", "Casual")
    val salaryTypeOptions = listOf("Monthly")
    val classificationOptions = listOf(
        "Accounting",
        "Advertising, Arts & Media",
        "Banking & Financial Service",
        "Computer Science",
        "Construction",
        "Consulting & Architecture",
        "Design & Architecture",
        "Education & Training",
        "Engineering"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
    ) {
        // Header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Job preferences",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Availability Section
            ExpandableSection(
                title = "Availability",
                isExpanded = availabilityExpanded,
                onToggle = { availabilityExpanded = !availabilityExpanded }
            ) {
                availabilityOptions.forEach { option ->
                    RadioButtonItem(
                        text = option,
                        isSelected = selectedAvailability == option,
                        onSelect = { selectedAvailability = option }
                    )
                }
            }

            // Preferred Work Types Section
            ExpandableSection(
                title = "Preferred work types",
                isExpanded = workTypesExpanded,
                onToggle = { workTypesExpanded = !workTypesExpanded }
            ) {
                workTypeOptions.forEach { option ->
                    CheckboxItem(
                        text = option,
                        isChecked = selectedWorkTypes.contains(option),
                        onCheckedChange = { checked ->
                            selectedWorkTypes = if (checked) {
                                selectedWorkTypes + option
                            } else {
                                selectedWorkTypes - option
                            }
                        }
                    )
                }
            }

            // Preferred Locations Section
            ExpandableSection(
                title = "Preferred locations",
                isExpanded = locationsExpanded,
                onToggle = { locationsExpanded = !locationsExpanded }
            ) {
                OutlinedTextField(
                    value = preferredLocation,
                    onValueChange = { preferredLocation = it },
                    placeholder = { Text("Enter location") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }

            // Salary Expectation Section
            ExpandableSection(
                title = "Salary expectation",
                isExpanded = salaryExpanded,
                onToggle = { salaryExpanded = !salaryExpanded }
            ) {
                // Salary Type Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    salaryTypeOptions.forEach { type ->
                        SalaryTypeButton(
                            text = type,
                            isSelected = selectedSalaryType == type,
                            onSelect = { selectedSalaryType = type },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Salary Amount Input
                OutlinedTextField(
                    value = salaryAmount,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } || input.isEmpty()) {
                            salaryAmount = input
                            salaryError = null
                        } else {
                            salaryError = "Please enter numbers only."
                        }
                    },
                    placeholder = { Text("Enter amount") },
                    leadingIcon = {
                        Text(
                            text = "MYR",
                            color = Color(0xFF3B82F6),
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = salaryError != null
                )
                if (salaryError != null) {
                    Text(
                        text = salaryError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                    )
                }
            }

            // Classification of Interest Section
            ExpandableSection(
                title = "Classification of interest",
                isExpanded = classificationsExpanded,
                onToggle = { classificationsExpanded = !classificationsExpanded }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    classificationOptions.forEach { classification ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selectedClassifications.contains(classification),
                                    onClick = {
                                        selectedClassifications = if (selectedClassifications.contains(classification)) {
                                            selectedClassifications - classification
                                        } else {
                                            selectedClassifications + classification
                                        }
                                    }
                                )
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = classification,
                                fontSize = 16.sp,
                                color = Color.Black
                            )
                            Checkbox(
                                checked = selectedClassifications.contains(classification),
                                onCheckedChange = { checked ->
                                    selectedClassifications = if (checked) {
                                        selectedClassifications + classification
                                    } else {
                                        selectedClassifications - classification
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Save Button
        Button(
            onClick = {
                jobPreferencesViewModel.saveJobPreferences(
                    JobPreferences(
                        availability = selectedAvailability,
                        preferredWorkTypes = selectedWorkTypes,
                        preferredLocations = preferredLocation,
                        salaryType = selectedSalaryType,
                        salaryExpectation = salaryAmount,
                        classificationsOfInterest = selectedClassifications
                    )
                )
                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E3B82)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Save",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ExpandableSection(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF9CA3AF).copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(12.dp),
            onClick = onToggle
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = Color.Black
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun RadioButtonItem(
    text: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                onClick = onSelect
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            color = Color.Black
        )
        RadioButton(
            selected = isSelected,
            onClick = onSelect
        )
    }
}

@Composable
fun CheckboxItem(
    text: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            color = Color.Black
        )
        Checkbox(
            checked = isChecked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SalaryTypeButton(
    text: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onSelect,
        modifier = modifier.height(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFF2E3B82) else Color.White,
            contentColor = if (isSelected) Color.White else Color.Black
        ),
        shape = RoundedCornerShape(8.dp),
        border = if (!isSelected) ButtonDefaults.outlinedButtonBorder else null
    ) {
        Text(
            text = text,
            fontSize = 14.sp
        )
    }
}
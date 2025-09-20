package com.example.careernest.ui.screens.employee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.careernest.ui.viewmodels.employee.EducationViewModel

@Composable
fun AddEducationScreen(
    navController: NavController,
    educationViewModel: EducationViewModel,
    educationId: String?
) {
    val isEditing = educationId != null
    val existingEducation = if (isEditing) {
        educationViewModel.getEducationById(educationId)
    } else {
        null
    }

    var courseOrQualification by rememberSaveable { mutableStateOf(existingEducation?.courseOrQualification ?: "") }
    var institution by rememberSaveable { mutableStateOf(existingEducation?.institution ?: "") }
    var expectedFinish by rememberSaveable { mutableStateOf(existingEducation?.expectedFinish ?: "") }
    var courseHighlights by rememberSaveable { mutableStateOf(existingEducation?.courseHighlights ?: "") }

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
                text = if (isEditing) "Edit education" else "Add education",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Form fields
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Course or Qualification
            EducationField(
                label = "Course or qualification:",
                value = courseOrQualification,
                onValueChange = { courseOrQualification = it },
                placeholder = "Enter course or qualification",
                singleLine = true
            )

            // Institution
            EducationField(
                label = "Institution:",
                value = institution,
                onValueChange = { institution = it },
                placeholder = "Enter institution",
                singleLine = true
            )

            // Expected Finish
            EducationField(
                label = "Expected finish (optional):",
                value = expectedFinish,
                onValueChange = { expectedFinish = it },
                placeholder = "Enter month/year",
                singleLine = true
            )

            // Course Highlights
            EducationField(
                label = "Course highlights (option):",
                value = courseHighlights,
                onValueChange = { courseHighlights = it },
                placeholder = "Add activities, projects, awards or achievements during your study.",
                singleLine = false,
                minLines = 4
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Save Button
        Button(
            onClick = {
                if (isEditing) {
                    educationViewModel.updateEducation(
                        id = educationId!!,
                        course = courseOrQualification,
                        institution = institution,
                        finishDate = expectedFinish,
                        highlights = courseHighlights
                    )
                } else {
                    educationViewModel.addEducation(
                        course = courseOrQualification,
                        institution = institution,
                        finishDate = expectedFinish,
                        highlights = courseHighlights
                    )
                }
                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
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
fun EducationField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    Column {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color(0xFF6B7280),
                    fontSize = 16.sp
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFF9CA3AF).copy(alpha = 0.3f),
                focusedContainerColor = Color(0xFF9CA3AF).copy(alpha = 0.3f),
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Color(0xFF3B82F6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            singleLine = singleLine,
            minLines = minLines
        )
    }
}
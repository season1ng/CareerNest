package com.example.careernest.ui.screens.employee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careernest.data.model.*
import com.example.careernest.ui.screens.ResumeViewModelFactory
import com.example.careernest.ui.viewmodels.employee.ResumeViewModel
import com.example.careernest.ui.viewmodels.employee.ResumeFormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeFormScreen(
    navController: NavController,
    resumeViewModel: ResumeViewModel = viewModel(factory = ResumeViewModelFactory(LocalContext.current.applicationContext)),
    formViewModel: ResumeFormViewModel = viewModel()
) {
    val resume by resumeViewModel.resume.collectAsState()
    val isLoading by resumeViewModel.isLoading.collectAsState()
    
    // Initialize form state from existing resume (only once)
    LaunchedEffect(resume) {
        if (resume != null && formViewModel.personalInfo.fullName.isBlank()) {
            formViewModel.initializeFromResume(resume)
        }
    }
    
    // Use ViewModel state instead of local state (survives configuration changes)
    val personalInfo = formViewModel.personalInfo
    val educationList = formViewModel.educationList
    val workExperienceList = formViewModel.workExperienceList
    val coreSkills = formViewModel.coreSkills
    val additionalExpertise = formViewModel.additionalExpertise
    val newSkill = formViewModel.newSkill

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
    ) {
        // Header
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
            Text(
                text = "Resume Details",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // Personal Information Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Personal Information",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E3B82),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                OutlinedTextField(
                    value = personalInfo.fullName,
                    onValueChange = { formViewModel.updatePersonalInfo(personalInfo.copy(fullName = it)) },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
                
                OutlinedTextField(
                    value = personalInfo.title,
                    onValueChange = { formViewModel.updatePersonalInfo(personalInfo.copy(title = it)) },
                    label = { Text("Job Title") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
                
                OutlinedTextField(
                    value = personalInfo.phone,
                    onValueChange = { formViewModel.updatePersonalInfo(personalInfo.copy(phone = it)) },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
                
                OutlinedTextField(
                    value = personalInfo.email,
                    onValueChange = { formViewModel.updatePersonalInfo(personalInfo.copy(email = it)) },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
                
                OutlinedTextField(
                    value = personalInfo.address,
                    onValueChange = { formViewModel.updatePersonalInfo(personalInfo.copy(address = it)) },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
                
                OutlinedTextField(
                    value = personalInfo.profile,
                    onValueChange = { formViewModel.updatePersonalInfo(personalInfo.copy(profile = it)) },
                    label = { Text("Profile Summary") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }
        }

        // Education Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Education",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E3B82)
                    )
                    IconButton(
                        onClick = { 
                            formViewModel.updateEducationList(educationList + Education())
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Education")
                    }
                }
                
                educationList.forEachIndexed { index, education ->
                    Column(
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Education ${index + 1}",
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (educationList.size > 1) {
                                IconButton(
                                    onClick = { 
                                        formViewModel.updateEducationList(educationList.filterIndexed { i, _ -> i != index })
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove")
                                }
                            }
                        }
                        
                        OutlinedTextField(
                            value = education.degree,
                            onValueChange = { 
                                formViewModel.updateEducationItem(index, education.copy(degree = it))
                            },
                            label = { Text("Degree") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        
                        OutlinedTextField(
                            value = education.institution,
                            onValueChange = { 
                                formViewModel.updateEducationItem(index, education.copy(institution = it))
                            },
                            label = { Text("Institution") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        
                        OutlinedTextField(
                            value = education.location,
                            onValueChange = { 
                                formViewModel.updateEducationItem(index, education.copy(location = it))
                            },
                            label = { Text("Location") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        
                        OutlinedTextField(
                            value = education.department,
                            onValueChange = { 
                                formViewModel.updateEducationItem(index, education.copy(department = it))
                            },
                            label = { Text("Department/Field") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = education.startYear,
                                onValueChange = { 
                                    formViewModel.updateEducationItem(index, education.copy(startYear = it))
                                },
                                label = { Text("Start Year") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black
                                )
                            )
                            
                            OutlinedTextField(
                                value = education.endYear,
                                onValueChange = { 
                                    formViewModel.updateEducationItem(index, education.copy(endYear = it))
                                },
                                label = { Text("End Year") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black
                                )
                            )
                        }
                    }
                }
            }
        }
        
        // Add Education Button
        Button(
            onClick = { formViewModel.addEducationItem() },
            modifier = Modifier.padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E3B82))
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Education")
        }

        // Work Experience Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Work Experience",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E3B82)
                    )
                    IconButton(
                        onClick = { 
                            formViewModel.updateWorkExperienceList(workExperienceList + WorkExperience())
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Experience")
                    }
                }
                
                workExperienceList.forEachIndexed { index, experience ->
                    Column(
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Experience ${index + 1}",
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (workExperienceList.size > 1) {
                                IconButton(
                                    onClick = { 
                                    formViewModel.removeWorkExperienceItem(index)
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove")
                                }
                            }
                        }
                        
                        OutlinedTextField(
                            value = experience.position,
                            onValueChange = { 
                                formViewModel.updateWorkExperienceItem(index, experience.copy(position = it))
                            },
                            label = { Text("Position") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        
                        OutlinedTextField(
                            value = experience.company,
                            onValueChange = { 
                                formViewModel.updateWorkExperienceItem(index, experience.copy(company = it))
                            },
                            label = { Text("Company") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        
                        OutlinedTextField(
                            value = experience.location,
                            onValueChange = { 
                                formViewModel.updateWorkExperienceItem(index, experience.copy(location = it))
                            },
                            label = { Text("Location") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = experience.startDate,
                                onValueChange = { 
                                    formViewModel.updateWorkExperienceItem(index, experience.copy(startDate = it))
                                },
                                label = { Text("Start Date") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black
                                )
                            )
                            
                            OutlinedTextField(
                                value = experience.endDate,
                                onValueChange = { 
                                    formViewModel.updateWorkExperienceItem(index, experience.copy(endDate = it))
                                },
                                label = { Text("End Date") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black
                                )
                            )
                        }
                        
                        // Responsibilities
                        Text(
                            text = "Responsibilities:",
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        
                        experience.responsibilities.forEachIndexed { respIndex, responsibility ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = responsibility,
                                    onValueChange = { newValue ->
                                        formViewModel.updateWorkExperienceResponsibility(index, respIndex, newValue)
                                    },
                                    label = { Text("Responsibility ${respIndex + 1}") },
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black
                                    )
                                )
                                IconButton(
                                    onClick = {
                                        formViewModel.removeWorkExperienceResponsibility(index, respIndex)
                                    }
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Remove Responsibility")
                                }
                            }
                        }
                        
                        Button(
                            onClick = {
                                formViewModel.addWorkExperienceResponsibility(index)
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Add Responsibility")
                        }
                    }
                }
            }
        }

        // Core Skills Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Core Skills",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E3B82),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newSkill,
                        onValueChange = { formViewModel.updateNewSkill(it) },
                        label = { Text("Add Skill") },
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        )
                    )
                    Button(
                        onClick = {
                            if (newSkill.isNotBlank()) {
                                formViewModel.updateCoreSkills(coreSkills + newSkill)
                                formViewModel.updateNewSkill("")
                            }
                        }
                    ) {
                        Text("Add")
                    }
                }
                
                // Display skills
                coreSkills.forEachIndexed { index, skill ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "• $skill",
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                formViewModel.removeCoreSkill(index)
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove Skill")
                        }
                    }
                }
            }
        }

        // Additional Expertise Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Additional Expertise",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E3B82)
                    )
                    IconButton(
                        onClick = { 
                            formViewModel.updateAdditionalExpertise(additionalExpertise + AdditionalExpertise())
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Expertise")
                    }
                }
                
                additionalExpertise.forEachIndexed { index, expertise ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = expertise.skill,
                            onValueChange = { 
                                formViewModel.updateAdditionalExpertiseItem(index, expertise.copy(skill = it))
                            },
                            label = { Text("Skill") },
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        OutlinedTextField(
                            value = expertise.experience,
                            onValueChange = { 
                                formViewModel.updateAdditionalExpertiseItem(index, expertise.copy(experience = it))
                            },
                            label = { Text("Experience") },
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        IconButton(
                            onClick = {
                                formViewModel.updateAdditionalExpertise(additionalExpertise.filterIndexed { i, _ -> i != index })
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove")
                        }
                    }
                }
            }
        }

        // Save Button
        Button(
            onClick = {
                val updatedResume = formViewModel.getCurrentResumeState(resume)
                resumeViewModel.saveResumeDetails(updatedResume)
                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E3B82)
            ),
            shape = RoundedCornerShape(16.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(
                    text = "Save Resume",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}
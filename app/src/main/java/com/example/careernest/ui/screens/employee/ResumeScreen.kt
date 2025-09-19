package com.example.careernest.ui.screens.employee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careernest.data.model.*
import com.example.careernest.ui.screens.ResumeViewModelFactory
import com.example.careernest.ui.viewmodels.employee.ResumeViewModel

@Composable
fun ResumeScreen(
    navController: NavController,
    resumeViewModel: ResumeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = ResumeViewModelFactory(LocalContext.current.applicationContext))
) {
    val resume by resumeViewModel.resume.collectAsState()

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
                text = "Resume/CV",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (resume != null && (resume!!.personalInfo.fullName.isNotBlank() || 
                              resume!!.education.isNotEmpty() || 
                              resume!!.workExperience.isNotEmpty())) {
            // Display Resume Content
            ResumeContentView(resume!!)
        } else {
            // Show empty state
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(400.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0)),
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = "Resume",
                        modifier = Modifier.size(80.dp),
                        tint = Color.Gray
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "No Resume Details",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    
                    Text(
                        text = "Create your professional resume by filling in your details",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

            // Edit/Create Resume Button - Single button for form-based resume
            Button(
                onClick = {
                    navController.navigate("resume_form")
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
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (resume?.personalInfo?.fullName?.isNotBlank() == true) "Edit Resume" else "Create Resume",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ResumeContentView(resume: Resume) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Header with Name and Title
            if (resume.personalInfo.fullName.isNotBlank()) {
                Text(
                    text = resume.personalInfo.fullName.uppercase(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            if (resume.personalInfo.title.isNotBlank()) {
                Text(
                    text = resume.personalInfo.title.uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF4CAF50),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Column
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Profile Section
                    if (resume.personalInfo.profile.isNotBlank()) {
                        SectionHeader("PROFILE")
                        Text(
                            text = resume.personalInfo.profile,
                            fontSize = 12.sp,
                            color = Color.Black,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    // Contacts Section
                    SectionHeader("CONTACTS")
                    if (resume.personalInfo.phone.isNotBlank()) {
                        ContactItem("📞", resume.personalInfo.phone)
                    }
                    if (resume.personalInfo.email.isNotBlank()) {
                        ContactItem("✉️", resume.personalInfo.email)
                    }
                    if (resume.personalInfo.address.isNotBlank()) {
                        ContactItem("📍", resume.personalInfo.address)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Core Skills Section
                    if (resume.coreSkills.isNotEmpty()) {
                        SectionHeader("CORE SKILLS")
                        resume.coreSkills.forEach { skill ->
                            SkillItem(skill)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Additional Expertise Section
                    if (resume.additionalExpertise.isNotEmpty()) {
                        SectionHeader("ADDITIONAL EXPERTISE")
                        resume.additionalExpertise.forEach { expertise ->
                            AdditionalExpertiseItem(expertise.skill, expertise.experience)
                        }
                    }
                }

                // Right Column
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Education Section
                    if (resume.education.isNotEmpty()) {
                        SectionHeader("EDUCATION")
                        resume.education.forEach { education ->
                            EducationItem(education)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Work Experience Section
                    if (resume.workExperience.isNotEmpty()) {
                        SectionHeader("WORK EXPERIENCE")
                        resume.workExperience.forEach { experience ->
                            WorkExperienceItem(experience)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Column {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        HorizontalDivider(
            color = Color(0xFF4CAF50),
            thickness = 2.dp,
            modifier = Modifier
                .width(40.dp)
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
fun ContactItem(icon: String, text: String) {
    Row(
        modifier = Modifier.padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            fontSize = 12.sp,
            modifier = Modifier.width(20.dp)
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.Black
        )
    }
}

@Composable
fun SkillItem(skill: String) {
    Row(
        modifier = Modifier.padding(bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "●",
            fontSize = 12.sp,
            color = Color(0xFF4CAF50),
            modifier = Modifier.width(16.dp)
        )
        Text(
            text = skill,
            fontSize = 12.sp,
            color = Color.Black
        )
    }
}

@Composable
fun AdditionalExpertiseItem(skill: String, experience: String) {
    Row(
        modifier = Modifier.padding(bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "●",
            fontSize = 12.sp,
            color = Color(0xFF4CAF50),
            modifier = Modifier.width(16.dp)
        )
        Text(
            text = if (experience.isNotBlank()) "$experience $skill" else skill,
            fontSize = 12.sp,
            color = Color.Black
        )
    }
}

@Composable
fun EducationItem(education: Education) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            Text(
                text = "●",
                fontSize = 12.sp,
                color = Color(0xFF4CAF50),
                modifier = Modifier.width(16.dp)
            )
            Text(
                text = education.degree,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        
        if (education.institution.isNotBlank()) {
            Text(
                text = education.institution,
                fontSize = 11.sp,
                color = Color.Black,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        
        if (education.location.isNotBlank()) {
            Text(
                text = education.location,
                fontSize = 10.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = Color.Gray,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        
        if (education.department.isNotBlank()) {
            Text(
                text = education.department,
                fontSize = 10.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = Color.Gray,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        
        if (education.startYear.isNotBlank() || education.endYear.isNotBlank()) {
            Text(
                text = "${education.startYear}-${education.endYear}",
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}

@Composable
fun WorkExperienceItem(experience: WorkExperience) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            Text(
                text = "●",
                fontSize = 12.sp,
                color = Color(0xFF4CAF50),
                modifier = Modifier.width(16.dp)
            )
            Text(
                text = experience.position,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        
        if (experience.company.isNotBlank()) {
            Text(
                text = experience.company.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(start = 16.dp, bottom = 2.dp)
            )
        }
        
        if (experience.location.isNotBlank()) {
            Text(
                text = experience.location,
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        
        if (experience.startDate.isNotBlank() || experience.endDate.isNotBlank()) {
            Text(
                text = "${experience.startDate} - ${experience.endDate}",
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
            )
        }
        
        // Responsibilities
        experience.responsibilities.forEach { responsibility ->
            if (responsibility.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "• ",
                        fontSize = 10.sp,
                        color = Color.Black
                    )
                    Text(
                        text = responsibility,
                        fontSize = 10.sp,
                        color = Color.Black,
                        lineHeight = 12.sp
                    )
                }
            }
        }
    }
}
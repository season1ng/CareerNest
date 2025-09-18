package com.example.careernest.ui.screens.employee

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careernest.ui.viewmodels.employee.ResumeViewModel
import com.example.careernest.utils.FileUtils
import androidx.compose.ui.platform.LocalContext
import com.example.careernest.ui.screens.ResumeViewModelFactory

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

        // Your Resume Section
        Text(
            text = "Your Resume",
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (resume != null) {
            // Show uploaded resume
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(400.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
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
                    // File Icon
                    Icon(
                        Icons.Default.Description,
                        contentDescription = "Resume File",
                        modifier = Modifier.size(80.dp),
                        tint = Color(0xFF2E3B82)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = resume!!.fileName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "File Type: ${resume!!.fileType.uppercase()}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = "Size: ${FileUtils.formatFileSize(resume!!.fileSize)}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = "Uploaded: ${FileUtils.formatDate(resume!!.uploadDate)}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // View Resume Button
                    OutlinedButton(
                        onClick = {
                            navController.navigate(
                                "resume_viewer/${Uri.encode(resume!!.filePath)}/${Uri.encode(resume!!.fileName)}/${resume!!.fileType}"
                            )
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF2E3B82)
                        )
                    ) {
                        Text("View Resume")
                    }
                }
            }
        } else {
            // Show placeholder resume preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(500.dp),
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
                    // Simple upload icon
                    Icon(
                        Icons.Default.Upload,
                        contentDescription = "Upload Resume",
                        modifier = Modifier.size(80.dp),
                        tint = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "No resume uploaded yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Upload your resume to get started",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Edit Button
        Button(
            onClick = {
                navController.navigate("edit_resume")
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
                text = if (resume != null) "Replace Resume" else "Upload Resume",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
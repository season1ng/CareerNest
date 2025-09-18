package com.example.careernest.ui.screens.employee

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careernest.ui.screens.ResumeViewModelFactory
import com.example.careernest.ui.viewmodels.employee.ResumeViewModel
import com.example.careernest.utils.FileUtils
import java.io.File

private fun shareFile(context: Context, file: File, fileName: String) {
    try {
        if (!file.exists()) {
            // Show toast or snackbar that file doesn't exist
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = getMimeType(file.extension)
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "My Resume - $fileName")
            putExtra(Intent.EXTRA_TEXT, "Sharing my resume: $fileName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share Resume"))
    } catch (e: Exception) {
        // Handle error - show toast or log
        e.printStackTrace()
    }
}

private fun openFileExternally(context: Context, file: File, fileName: String) {
    try {
        if (!file.exists()) {
            // Show toast or snackbar that file doesn't exist
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val openIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, getMimeType(file.extension))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        context.startActivity(Intent.createChooser(openIntent, "Open with"))
    } catch (e: Exception) {
        // Handle error - show toast or log
        e.printStackTrace()
    }
}

private fun getMimeType(extension: String): String {
    return when (extension.lowercase()) {
        "pdf" -> "application/pdf"
        "doc" -> "application/msword"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        "txt" -> "text/plain"
        else -> "*/*"
    }
}

@Composable
fun ResumeViewerScreen(
    navController: NavController,
    filePath: String,
    fileName: String,
    fileType: String,
    resumeViewModel: ResumeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = ResumeViewModelFactory(LocalContext.current.applicationContext))
) {
    val context = LocalContext.current
    val resume by resumeViewModel.resume.collectAsState()
    val file = remember(filePath, resume?.isUploaded) { File(filePath) }
    val isLoading by resumeViewModel.isLoading.collectAsState()
    val errorMessage by resumeViewModel.errorMessage.collectAsState()

    // Auto-download from cloud is not supported since file content is not stored in Firestore

    // Show error message
    errorMessage?.let { message ->
        LaunchedEffect(message) {
            // Show snackbar or toast
            kotlinx.coroutines.delay(3000)
            resumeViewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // Header with back button and share
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Resume Viewer",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = fileName,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            IconButton(
                onClick = {
                    shareFile(context, file, fileName)
                }
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = "Share",
                    tint = Color.Black
                )
            }
        }

        // Error message display
        errorMessage?.let { message ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = message,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // File info and action buttons
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // File icon
                Icon(
                    Icons.Default.Description,
                    contentDescription = "Resume File",
                    modifier = Modifier.size(120.dp),
                    tint = Color(0xFF2E3B82)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = fileName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "File Type: ${fileType.uppercase()}",
                    fontSize = 16.sp,
                    color = Color.Gray
                )

                if (file.exists()) {
                    Text(
                        text = "File Size: ${FileUtils.formatFileSize(file.length())}",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Removed Save button. Users can now only save from Edit Resume screen.

                // Download from cloud is not supported since file content is not stored in Firestore

                // Open with external app button
                Button(
                    onClick = { openFileExternally(context, File(filePath), fileName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E3B82)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = file.exists() && !isLoading
                ) {
                    if (isLoading && !file.exists()) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White
                        )
                    } else {
                        Icon(
                            Icons.Default.OpenInNew,
                            contentDescription = "Open",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Open with ${FileUtils.getAppTypeForFile(fileType)}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Share button
                OutlinedButton(
                    onClick = { shareFile(context, File(filePath), fileName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = file.exists() && !isLoading
                ) {
                    if (isLoading && !file.exists()) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color(0xFF2E3B82)
                        )
                    } else {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color(0xFF2E3B82)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Share Resume",
                            color = Color(0xFF2E3B82),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F8FF)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (resume?.isUploaded == true)
                            "✓ Your resume is safely stored in the cloud and can be accessed from any device."
                        else
                            "💡 Save to cloud to access your resume from any device and ensure it's safely backed up.",
                        fontSize = 14.sp,
                        color = Color(0xFF2E3B82),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}
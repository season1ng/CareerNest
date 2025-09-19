package com.example.careernest.ui.screens.employee

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack // Use AutoMirrored
import androidx.compose.material.icons.automirrored.filled.Logout  // Use AutoMirrored
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careernest.ui.viewmodels.employee.ProfileViewModel
import com.example.careernest.ui.viewmodels.employee.UserViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.layout.ContentScale
import com.example.careernest.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    onSignedOut: () -> Unit,
    userViewModel: UserViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val user by userViewModel.user.collectAsState()
    val context = LocalContext.current
    val isLoading by userViewModel.isLoading.collectAsState()

    var showProfilePictureDialog by remember { mutableStateOf(false) }

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            userViewModel.updateProfilePicture(context, it)
        }
    }

    val signedOut by profileViewModel.signedOut.collectAsState()
    LaunchedEffect(signedOut) {
        if (signedOut) {
            onSignedOut()
            profileViewModel.onNavigationHandled()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { profileViewModel.onSignOutClicked() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)){
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically){
                        ProfilePictureComponent(
                            user = user,
                            isLoading = isLoading,
                            onClick = { showProfilePictureDialog = true },
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = if (user.firstName.isNotEmpty() && user.lastName.isNotEmpty()) { "${user.firstName} ${user.lastName}" } else { "Your Name" }, color = MaterialTheme.colorScheme.onPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text(text = user.email.ifEmpty { "your.email@example.com" }, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f), fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(modifier = Modifier.fillMaxWidth().clickable { navController.navigate("application") }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)), shape = RoundedCornerShape(8.dp)){
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically){
                            Icon(Icons.Default.Folder, contentDescription = "Application", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "Application", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly){
                        ApplicationStat("Pending:", user.pendingApplications.toString(), Color.Red)
                        ApplicationStat("Successful:", user.successfulApplications.toString(), Color.Green)
                        ApplicationStat("Cancel:", user.cancelledApplications.toString(), Color.Gray)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "Personal", modifier = Modifier.padding(horizontal = 16.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)){
                ProfileOption(icon = Icons.Default.Person, title = "Personal information", onClick = { navController.navigate("personal_information") })
                ProfileOption(icon = Icons.Default.Description, title = "Resume/CV Upload", onClick = { navController.navigate("resume") })
                ProfileOption(icon = Icons.Default.Work, title = "Job Preferences", onClick = { navController.navigate("job_preferences") })
                ProfileOption(icon = Icons.Default.School, title = "Education Background", onClick = { navController.navigate("education_background") })
            }
        }
    }

    if (showProfilePictureDialog) {
        ProfilePictureOptionsDialog(
            hasProfilePicture = user.profilePictureUrl.isNotEmpty(),
            onSelectFromGallery = {
                showProfilePictureDialog = false
                imagePickerLauncher.launch("image/*")
            },
            onDeletePicture = {
                showProfilePictureDialog = false
                userViewModel.deleteProfilePicture()
            },
            onDismiss = {
                showProfilePictureDialog = false
            }
        )
    }
}

@Composable
fun ProfilePictureComponent(
    user: User,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (user.profilePictureUrl.isNotEmpty()) {
            val imageBytes = try {
                Base64.decode(user.profilePictureUrl, Base64.DEFAULT)
            } catch (e: Exception) {
                null
            }
            if (imageBytes != null) {
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Profile Picture",
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        // Show loading indicator or camera icon overlay (only if no profile picture)
        if (user.profilePictureUrl.isEmpty() || isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = "Change Picture",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}



@Composable
fun ProfilePictureOptionsDialog(
    hasProfilePicture: Boolean,
    onSelectFromGallery: () -> Unit,
    onDeletePicture: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profile Picture") },
        text = {
            Column {
                Text("Choose an option:")
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectFromGallery() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.PhotoLibrary,
                        contentDescription = "Gallery",
                        tint = Color(0xFF2E3B82)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = if (hasProfilePicture) "Replace Picture" else "Select from Gallery",
                        fontSize = 16.sp
                    )
                }

                if (hasProfilePicture) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDeletePicture() }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Remove Picture",
                            fontSize = 16.sp,
                            color = Color.Red
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ApplicationStat(label: String, value: String, valueColor: Color){
    Row(verticalAlignment = Alignment.CenterVertically){
        Text(text = label, color = MaterialTheme.colorScheme.onPrimary, fontSize = 14.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ProfileOption(icon: ImageVector, title: String, onClick: () -> Unit){
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), onClick = onClick){
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically){
            Icon(imageVector = icon, contentDescription = title, tint = Color.Black, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}
//package com.example.careernest.ui.screens.employee
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.ArrowBack
//import androidx.compose.material3.*
//import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.NavController
//import coil.compose.AsyncImage
//import com.example.careernest.data.model.ApplicationStatus
//import com.example.careernest.data.model.Application
//import com.example.careernest.data.model.Job
//import com.example.careernest.ui.viewmodels.employee.ApplicationViewModel
//import com.example.careernest.ui.viewmodels.jobs.JobViewModel
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ApplicationScreen(
//    navController: NavController,
//    applicationViewModel: ApplicationViewModel = viewModel(),
//) {
//    val selectedTabIndex by applicationViewModel.selectedTabIndex.collectAsState()
//    val applications by applicationViewModel.filteredApplications.collectAsState()
//    val jobsMap by applicationViewModel.jobsForApplications.collectAsState()
//
//    val tabTitles = listOf("Pending", "Successful", "Cancelled")
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Application", fontWeight = FontWeight.Bold) },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
//            )
//        },
//        containerColor = Color(0xFFF5F5F5)
//    ) { paddingValues ->
//        Column(modifier = Modifier.padding(paddingValues)) {
//            TabRow(
//                selectedTabIndex = selectedTabIndex,
//                containerColor = Color.Transparent,
//                contentColor = Color(0xFF2E3B82),
//                indicator = { tabPositions ->
//                    TabRowDefaults.Indicator(
//                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
//                        color = Color(0xFF2E3B82),
//                        height = 3.dp
//                    )
//                }
//            ) {
//                tabTitles.forEachIndexed { index, title ->
//                    Tab(
//                        selected = selectedTabIndex == index,
//                        onClick = { applicationViewModel.selectTab(index) },
//                        text = {
//                            Text(
//                                text = title,
//                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
//                            )
//                        }
//                    )
//                }
//            }
//
//            LazyColumn(
//                modifier = Modifier.fillMaxSize(),
//                contentPadding = PaddingValues(16.dp),
//                verticalArrangement = Arrangement.spacedBy(12.dp)
//            ) {
//                items(applications) { application ->
//                    val job = jobsMap[application.jobId]
//                    if (job != null) {
//                        ApplicationItem(application = application, job = job)
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun ApplicationItem(application: Application, job: Job) {
//    Card(
//        modifier = Modifier
//            .padding(8.dp)
//            .fillMaxWidth()
//            .height(250.dp), // fixed height so halves look balanced
//        shape = MaterialTheme.shapes.medium,
//        elevation = CardDefaults.cardElevation(4.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.surface
//        )
//    ) {
//        Column {
//            Row(
//                modifier = Modifier
//                    .weight(0.5f)
//                    .fillMaxWidth()
//                    .background(MaterialTheme.colorScheme.primary)
//                    .padding(12.dp),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.Center
//            ) {
//                // Placeholder Logo
//                Box(
//                    modifier = Modifier
//                        .size(65.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    AsyncImage(
//                        model = job.companyLogo,
//                        contentDescription = "Company Logo",
//                        modifier = Modifier.size(65.dp) // shrink image inside the box
//                    )
//                }
//
//                Spacer(modifier = Modifier.width(12.dp))
//
//                Text(
//                    text = job.companyName,
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.onPrimary
//                )
//            }
//
//            Divider()
//
//            Column(modifier = Modifier.padding(16.dp)) {
//                Text(
//                    text = "${job.title} · ${job.type}",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold
//                )
//                Spacer(Modifier.height(4.dp))
//                Text(text = job.location, fontSize = 14.sp, color = Color.Gray)
//                Spacer(Modifier.height(4.dp))
//                Text(text = job.workHours.toString() + " hours", fontSize = 14.sp, color = Color.Gray)
//                Spacer(Modifier.height(8.dp))
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.SpaceBetween
//                ) {
//                    Text(
//                        text = "${job.minSalary} - ${job.maxSalary}",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color(0xFF2E3B82)
//                    )
//
//                    when (application.status) {
//                        ApplicationStatus.PENDING -> Text("Pending", color = Color.Gray)
//                        ApplicationStatus.SUCCESSFUL -> Button(onClick = { /* review */ }) { Text("Write a review") }
//                        ApplicationStatus.CANCELLED -> Text("Cancelled", color = Color.Red)
//                    }
//                }
//            }
//        }
//    }
//}
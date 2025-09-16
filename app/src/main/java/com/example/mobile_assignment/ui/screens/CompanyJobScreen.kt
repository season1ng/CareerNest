package com.example.mobile_assignment.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mobile_assignment.data.models.Candidate
import com.example.mobile_assignment.data.models.Company
import com.example.mobile_assignment.data.models.Job
import com.example.mobile_assignment.ui.components.JobCard
import com.example.mobile_assignment.ui.components.MicrosoftLogo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyJobScreen(navController: NavController) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Uploaded Jobs", "Applications", "Matched Employees")

    // --- Mock Data (Ideally from a ViewModel) ---
    val company = Company()
    val jobs = remember {
        listOf(
            Job(id = "1", title = "Technical Support Engineer", location = "Kuala Lumpur", description = "Help Desk & IT Support", appliedCount = 93),
            Job(id = "2", title = "Support Escalation Manager", location = "Kuala Lumpur (Hybrid)", description = "Escalation & ops", appliedCount = 40)
        )
    }
    val candidates = remember {
        listOf(
            Candidate(id = "1", name = "Jason Tan", position = "Technical Support Engineer", experience = "3 Years", skills = "Java, Python, C++", location = "Kuala Lumpur", matchPercentage = 90),
            Candidate(id = "2", name = "Lee Wei", position = "Support Engineer", experience = "2 Years", skills = "SQL, Networking", location = "Kuala Lumpur", matchPercentage = 75)
        )
    }

    // Use Scaffold for a proper Material 3 screen structure
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Apply padding from Scaffold
        ) {
            // --- Header ---
            CompanyHeader(company = company, navController = navController)

            // --- SOLVED: Use Material 3 PrimaryTabRow ---
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(text = title) }
                    )
                }
            }

            // --- Tab Content ---
            when (selectedTab) {
                0 -> UploadedJobsTab(jobs = jobs, navController = navController)
                1 -> ApplicationsTab(jobs = jobs, candidates = candidates)
                2 -> MatchedEmployeesTab(candidates = candidates)
            }
        }
    }
}

@Composable
private fun CompanyHeader(company: Company, navController: NavController) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF3F51B5),
        contentColor = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                MicrosoftLogo(size = 48.dp, modifier = Modifier.clickable {
                    navController.navigate("company_profile")
                })
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        company.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${company.rating} ★ \n(${company.reviewCount} reviews)",
                        color = Color.Yellow
                    )
                }
            }

            // Use the new overload with enabled param to avoid deprecation
            OutlinedButton(
                onClick = { navController.navigate("company_profile") },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profile",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("View or Edit Profile")
            }
        }
    }
}

@Composable
private fun UploadedJobsTab(jobs: List<Job>, navController: NavController) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Uploaded Jobs",
                textDecoration = TextDecoration.Underline,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Button(onClick = { navController.navigate("add_job") }) {
                Text("+ Upload new job")
            }
        }

        // --- SOLVED: Use LazyColumn for performance (already scrollable) ---
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(jobs, key = { it.id }) { job ->
                JobCard(job = job, onApplyClick = { /* your action */ })
            }
        }
    }
}

@Composable
private fun ApplicationsTab(jobs: List<Job>, candidates: List<Candidate>) {
    // --- SOLVED: Use LazyColumn for performance (already scrollable) ---
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Applications", style = MaterialTheme.typography.titleLarge)
        }
        item {
            // Example: showing the first job
            JobCard(job = jobs.first(), onApplyClick = {})
        }
        items(candidates, key = { it.id }) { candidate ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(candidate.name, fontWeight = FontWeight.Bold)
                    Text("${candidate.position} | ${candidate.experience}")
                    Text("Skills: ${candidate.skills}")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = {}) { Text("View Profile") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchedEmployeesTab(candidates: List<Candidate>) {
    // --- SOLVED: Use LazyColumn for performance (already scrollable) ---
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Matched Employees", style = MaterialTheme.typography.titleLarge)
        }
        items(candidates, key = { it.id }) { candidate ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${candidate.name} — ${candidate.matchPercentage}% match", fontWeight = FontWeight.Bold)
                    Text("${candidate.position} | ${candidate.experience}")
                    Text("Skills: ${candidate.skills}")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = {}) { Text("Invite") }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = {}) { Text("Message") }
                    }
                }
            }
        }
    }
}
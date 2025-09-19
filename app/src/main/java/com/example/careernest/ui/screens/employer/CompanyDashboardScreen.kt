    package com.example.careernest.ui.screens.employer

    import JobViewModelFactory
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.lazy.rememberLazyListState
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.Add
    import androidx.compose.material.icons.filled.Star
    import androidx.compose.material.icons.filled.Work
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.runtime.saveable.rememberSaveable
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.lifecycle.viewmodel.compose.viewModel
    import com.example.careernest.data.model.Job
    import com.example.careernest.data.repository.FakeApplicationRepository
    import com.example.careernest.data.repository.FakeCompanyRepository
    import com.example.careernest.data.repository.FakeJobRepository
    import com.example.careernest.data.repository.FakeUserRepository
    import com.example.careernest.data.repository.FirebaseApplicationRepository
    import com.example.careernest.data.repository.FirebaseCompanyRepository
    import com.example.careernest.data.repository.FirebaseJobRepository
    import com.example.careernest.data.repository.FirebaseUserRepository
    import com.example.careernest.ui.viewmodels.jobs.JobViewModel
    import com.example.careernest.ui.viewmodels.employer.CompanyViewModel
    import com.example.careernest.ui.viewmodels.employer.CompanyViewModelFactory
    import com.example.careernest.ui.viewmodels.employer.JobMatchedApplicantsViewModel
    import com.example.careernest.ui.viewmodels.employer.JobMatchedApplicantsViewModelFactory
    import com.google.firebase.firestore.FirebaseFirestore

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun CompanyDashboardScreen(
        onJobClick: (Job) -> Unit,
        onAddJob: () -> Unit,
        onViewApplicants: (String) -> Unit,
        onJobSelected: (String) -> Unit,
        currentUserId: String,
        // NOT USING MVVM LOGIC
        jobViewModel: JobViewModel,
        companyViewModel: CompanyViewModel
    ) {
        val uiState by jobViewModel.uiState.collectAsState()
        val company by companyViewModel.company.collectAsState()
        var selectedTab by rememberSaveable { mutableStateOf(0) }

        LaunchedEffect(currentUserId) {
            if (currentUserId.isNotBlank()) { // Ensure we have a valid ID
                companyViewModel.loadCompany(currentUserId)
                jobViewModel.loadJobsForCompany(currentUserId)
            }
        }
        Scaffold(
            floatingActionButton = {
                if (selectedTab == 0) {
                    FloatingActionButton(
                        onClick = onAddJob,
                        containerColor = Color(0xFF2E3B82)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Job", tint = Color.White)
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                CompanyHeader(
                    companyName = company?.name ?: "Loading...",
                    rating = company?.rating ?: 0.0,
                    reviewCount = company?.reviewCount ?: 0
                )

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = Color(0xFF2E3B82)
                ) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Uploaded Jobs") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("View Applications") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Matched Employees") })
                }

                when (selectedTab) {
                    0 -> UploadedJobsTab(uiState.jobs, uiState.isLoading, uiState.errorMessage, onJobClick, onViewApplicants)
                    1 -> ApplicationsTab(onViewApplicants, uiState.jobs)
                    2 -> MatchedEmployeesTab(jobs = uiState.jobs,
                        isLoading = uiState.isLoading,
                        errorMessage = uiState.errorMessage,
                        onJobSelected = onJobSelected)
                }
            }
        }
    }

    @Composable
    fun CompanyHeader(
        companyName: String,
        rating: Double,
        reviewCount: Int
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3B82))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo / Icon
                Box(
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    when (companyName) {
                        "Microsoft" -> {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFFF25022),
                                                Color(0xFF7FBA00),
                                                Color(0xFF00A4EF),
                                                Color(0xFFFFB900)
                                            )
                                        )
                                    )
                            )
                        }
                        "Google" -> {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF4285F4))
                            )
                        }
                        else -> {
                            Text(
                                text = companyName.take(1),
                                color = Color(0xFF2E3B82),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(companyName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("$rating ($reviewCount reviews)", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    @Composable
    fun UploadedJobsTab(
        jobs: List<Job>,
        isLoading: Boolean,
        errorMessage: String?,
        onJobClick: (Job) -> Unit,
        onViewApplicants: (String) -> Unit
    ) {
        Column(modifier = Modifier.fillMaxSize()
            .padding(16.dp)) {
            Text(
                text = "Recent Job Added",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(jobs) { job ->
                    val timePosted = calculateTimePosted(job.datePosted)

                    JobCard(
                        job = job,
                        onClick = { onJobClick(job) },
                        applicationCount = job.applicationCount,
                        department = job.department,
                        timePosted = timePosted
                    )
                }
            }

            errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    @Composable
    fun JobCard(
        job: Job,
        onClick: () -> Unit,
        applicationCount: Int = 0,
        department: String = "",
        timePosted: String = ""
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Job Title
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Location and Job Type
                Text(
                    text = "${job.location} (${job.type})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )

                // Department or additional info (only show if not empty)
                if (department.isNotEmpty()) {
                    Text(
                        text = department,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black
                    )
                }

                // Company info (only show if different from logged-in company)
                if (job.companyName.isNotEmpty()) {
                    Text(
                        text = job.companyName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Time and Application Count Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Time posted (only show if provided)
                    if (timePosted.isNotEmpty()) {
                        Text(
                            text = timePosted,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    // Application count badge
                    Surface(
                        color = Color(0xFF2E3B82),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "$applicationCount Apply",
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun ApplicationsTab(
        onViewApplicants: (String) -> Unit,
        jobs: List<Job>
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Recent Job Applications ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(jobs) { job ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Job Title
                            Text(
                                text = job.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Location and Job Type
                            Text(
                                text = "${job.location} (${job.type})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Black
                            )

                            if (job.department.isNotEmpty()) {
                                Text(
                                    text = job.department,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Black
                                )
                            }

                            if (job.companyName.isNotEmpty()) {
                                Text(
                                    text = job.companyName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Row with Time + Applications Count
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // You can add calculateTimePosted(job.datePosted) here if needed
                                Spacer(modifier = Modifier.width(1.dp))

                                // Application count badge (CLICKABLE in this tab)
                                Surface(
                                    color = Color(0xFF2E3B82),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.clickable { onViewApplicants(job.id) }
                                ) {
                                    Text(
                                        text = " View Apply",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun MatchedEmployeesTab(
        jobs: List<Job>,
        isLoading: Boolean,
        errorMessage: String?,
        onJobSelected: (String) -> Unit
    ) {
        // Preserve scroll state and other internal states
        val listState = rememberLazyListState()
        var lastLoadedTime by rememberSaveable { mutableStateOf(0L) }

        // Update last loaded time when jobs change
        LaunchedEffect(jobs.size) {
            if (jobs.isNotEmpty()) {
                lastLoadedTime = System.currentTimeMillis()
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                isLoading && jobs.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF2E3B82))
                    }
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                jobs.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Work,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No jobs found",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Gray
                            )
                            Text(
                                text = "Create some jobs first to see applicant matches",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState, // This preserves scroll position
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "header") { // Using key helps with recomposition
                            Column {
                                Text(
                                    text = "Choose a job to view matched applicants",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF2E3B82),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                // Show loading indicator if refreshing
                                if (isLoading) {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        color = Color(0xFF2E3B82)
                                    )
                                }
                            }
                        }

                        items(
                            items = jobs,
                            key = { job -> job.id } // Important: Use stable keys
                        ) { job ->
                            JobSelectionCard(
                                job = job,
                                applicantCount = job.applicationCount,
                                onClick = { onJobSelected(job.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun calculateTimePosted(datePosted: Long): String {
        val now = System.currentTimeMillis()
        val diffInMillis = now - datePosted
        val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)

        return when {
            diffInDays == 0L -> "Today"
            diffInDays == 1L -> "1 day ago"
            diffInDays < 30 -> "$diffInDays days ago"
            diffInDays < 365 -> "${diffInDays / 30} months ago"
            else -> "${diffInDays / 365} years ago"
        }
    }
package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.model.Candidate
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.ui.viewmodels.jobs.JobViewModel
import com.example.careernest.ui.viewmodels.jobs.JobViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicantsScreen(
    jobId: String,
    jobViewModel: JobViewModel = viewModel(
        factory = JobViewModelFactory(
            jobRepository = FakeJobRepository(),
            companyRepository = FakeCompanyRepository()
        )
    )
) {
    val candidates by jobViewModel.getCandidatesForJob(jobId).collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Applicants") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(candidates) { candidate ->
                CandidateItem(candidate)
            }
        }
    }
}

@Composable
fun CandidateItem(candidate: Candidate) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(candidate.name, style = MaterialTheme.typography.titleMedium)
            Text(candidate.position, style = MaterialTheme.typography.bodyMedium)
            Text(candidate.skills, style = MaterialTheme.typography.bodySmall)
            Text("${candidate.matchPercentage}% match", style = MaterialTheme.typography.bodySmall)
        }
    }
}

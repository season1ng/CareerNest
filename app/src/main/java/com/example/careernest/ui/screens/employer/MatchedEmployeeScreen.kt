//package com.example.careernest.ui.screens.employer
//
//
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import com.example.careernest.data.model.Candidate
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun MatchedEmployeeScreen(
//    matchedCandidates: List<Candidate>,
//    onCandidateClick: (Candidate) -> Unit
//) {
//    Scaffold(
//        topBar = { TopAppBar(title = { Text("Matched Employees") }) }
//    ) { padding ->
//        LazyColumn(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            items(matchedCandidates) { candidate ->
//                Card(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clickable { onCandidateClick(candidate) }
//                ) {
//                    Column(Modifier.padding(16.dp)) {
//                        Text(candidate.name, style = MaterialTheme.typography.titleMedium)
//                        Text(candidate.position)
//                        Text("Match: ${candidate.matchPercentage}%")
//                    }
//                }
//            }
//        }
//    }
//}
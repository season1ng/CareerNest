package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FirebaseCompanyRepository
import com.example.careernest.ui.viewmodels.employer.CompanyViewModel
import com.example.careernest.ui.viewmodels.employer.CompanyViewModelFactory
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyProfileScreen(

    companyId: String,
    onEditProfile: (() -> Unit)? = null,
    companyViewModel: CompanyViewModel = viewModel(
        factory = CompanyViewModelFactory(FirebaseCompanyRepository(FirebaseFirestore.getInstance()))
    ),
    onSignOut: () -> Unit = {}
) {
    val company by companyViewModel.company.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(companyId) {
        println("Loading company with ID: $companyId")
        companyViewModel.loadCompany(companyId)
    }

    LaunchedEffect(company) {
        println("Company loaded: $company")
    }

    Scaffold { padding ->
        company?.let { c ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Company Header Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(0.dp),
                    shape = RoundedCornerShape(0.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3B82))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Company Logo
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            when (c.name) {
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
                                        text = c.name.take(1),
                                        color = Color(0xFF2E3B82),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = c.name,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "Rating",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${c.rating} (${c.reviewCount} reviews)",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        IconButton(onClick = onSignOut) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign Out",
                                tint = MaterialTheme.colorScheme.surface
                            )
                        }
                    }
                }

                // Tab Row
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = Color(0xFF2E3B82)
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Profile") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            // Load reviews when tab is selected
                            companyViewModel.loadReviews(c.id)
                        },
                        text = { Text("Reviews") }
                    )
                }

                // Tab Content - Remove verticalScroll here since LazyColumn handles its own scrolling
                when (selectedTab) {
                    0 -> ProfileTab(
                        company = c,
                        onEditProfile = onEditProfile
                    )
                    1 -> ReviewsTab(
                        companyId = c.id,
                        companyViewModel = companyViewModel
                    )
                }
            }
        } ?: Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}
@Composable
fun ProfileTab(
    company: com.example.careernest.data.model.Company,
    onEditProfile: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        if (onEditProfile != null) {
            OutlinedButton(
                onClick = onEditProfile,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF2E3B82)
                )
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Profile")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        Text(
            text = "Company Overview",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = company.description.ifEmpty {
                "No company description available."
            },
            fontSize = 14.sp,
            color = Color.Gray,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Industry",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = company.industry ?: "Industry not specified",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ADD: Location Section
        Text(
            text = "Location",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = company.location ?: "Location not specified",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Founded",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = company.founded?.toString() ?: "Founded not specified",
            fontSize = 14.sp,
            color = Color.Gray
        )



        Spacer(modifier = Modifier.height(24.dp))

        // ADD: Number of Employees Section
        Text(
            text = "Number of Employees",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = company.employeeCount?.toString() ?: "Employee count not specified",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ADD: Specialties Section (always show, handle null case)
        Text(
            text = "Specialties",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = company.specialties ?: "No specialties specified",
            fontSize = 14.sp,
            color = Color.Gray,
            lineHeight = 20.sp
        )

    }
}

@Composable
fun ReviewsTab(
    companyId: String,
    companyViewModel: CompanyViewModel
) {
    val reviews by companyViewModel.reviews.collectAsState()

    // Load reviews when the composable is first created
    LaunchedEffect(companyId) {
        println("ReviewsTab: Loading reviews for company $companyId")
        companyViewModel.loadReviews(companyId)
    }

    // Debug: Log reviews state
    LaunchedEffect(reviews) {
        println("ReviewsTab: Reviews loaded: ${reviews.size} reviews")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            // Show loading indicator if available in your ViewModel
            // isLoading -> {
            //     CircularProgressIndicator(
            //         modifier = Modifier.align(Alignment.Center)
            //     )
            // }
            reviews.isEmpty() -> {
                // Show message when no reviews
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No reviews available",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Be the first to review this company!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
            else -> {
                // Show reviews list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(reviews) { review ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = review.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "by ${review.reviewerName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        repeat(review.rating.toInt()) {
                                            Icon(
                                                Icons.Default.Star,
                                                contentDescription = "Star",
                                                tint = Color(0xFFFFD700),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = review.rating.toString(),
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = review.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Pros: review.pros",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF4CAF50)
                                )
                                Text(
                                    text = "Cons: review.cons",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFF44336)
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${review.createdAt}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
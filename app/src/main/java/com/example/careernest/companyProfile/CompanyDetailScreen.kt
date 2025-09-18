package com.example.careernest.companyProfile
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

val NestBlue = Color(0xFF2C3E50) // Using a more specific blue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyDetailScreen(
    companyId: String,
    navController: NavController
) {
    // --- 1. WRAP YOUR UI IN A SCAFFOLD ---
    // Scaffold provides the structure for a TopAppBar.
    Scaffold(
        topBar = {
            // --- 2. ADD A TRANSPARENT TOP APP BAR ---
            TopAppBar(
                title = { /* The title is empty because your design has the name in the blue box */ },

                // --- 3. ADD THE NAVIGATION ICON (THE BACK BUTTON) ---
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            // Use a light color so it's visible on the blue background
                            tint = Color.White
                        )
                    }
                },

                // This makes the TopAppBar itself invisible, so your blue box shows through.
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { padding -> // Scaffold provides padding, but we'll ignore the top part.

        // --- YOUR ORIGINAL UI GOES HERE ---
        // I've wrapped it in a Box to layer the Scaffold's TopAppBar on top.
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                // --- THE BLUE BOX (HEADER) ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.3f)
                        .background(NestBlue), // Use the defined blue color
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        text = "Microsoft",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )
                }

                // --- THE COMPANY DESCRIPTION ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Company Overview",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "At Microsoft, we believe that technology " +
                                "is a powerful force for good and that " +
                                "meaningful innovation will contribute to " +
                                "a brighter world where everyone has " +
                                "access to the benefits and opportunities " +
                                "created by technology. Come as you " +
                                "are, thrive in an environment that helps " +
                                "you achieve more, and do what you love " +
                                "every day.",
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CompanyDetailScreenWithBackButtonPreview() {
    CompanyDetailScreen(
        companyId = "preview_id",
        navController = rememberNavController()
    )
}
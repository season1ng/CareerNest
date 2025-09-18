package com.example.careernest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.careernest.data.model.Job

@Composable
fun JobCard(job: Job, onApplyClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .height(250.dp), // fixed height so halves look balanced
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // UPPER HALF (Company + Logo)
            Row(
                modifier = Modifier
                    .weight(0.5f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                // Placeholder Logo
                Box(
                    modifier = Modifier
                        .size(65.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = job.companyLogo,
                        contentDescription = "Company Logo",
                        modifier = Modifier.size(65.dp) // shrink image inside the box
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = job.companyName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Divider()

            // LOWER HALF (Job details)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(job.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(job.type)
                    Text(job.location)
                    Text("${job.workHours} Hours / Day")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("RM${job.minSalary} - RM${job.maxSalary}")
                        Button(
                            onClick = onApplyClick,
                            modifier = Modifier.height(30.dp).width(100.dp),
                            contentPadding = PaddingValues(
                                horizontal = 16.dp, // keep reasonable horizontal padding
                                vertical = 0.dp     // lower vertical padding
                            )
                        ) {
                            Text("Apply", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
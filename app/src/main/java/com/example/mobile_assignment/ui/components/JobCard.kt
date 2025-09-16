package com.example.mobile_assignment.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobile_assignment.data.models.Job
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color

@Composable
fun JobCard(job: Job, onApplyClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(job.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(job.location, fontSize = 14.sp, color = Color.Gray)
            Spacer(Modifier.height(6.dp))
            Text(job.description, fontSize = 12.sp, color = Color.Gray, maxLines = 3)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = onApplyClick, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))) {
                    Text("${job.appliedCount} Apply", color = Color.White)
                }
            }
        }
    }
}

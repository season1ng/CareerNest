package com.example.mobile_assignment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.mobile_assignment.ui.navigation.JobManagementApp
import com.example.mobile_assignment.ui.theme.MOBILE_ASSIGNMENTTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MOBILE_ASSIGNMENTTheme {
                JobManagementApp()
            }
        }
    }
}

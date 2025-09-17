package com.example.careernest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.careernest.LoginPage.LoginScreen
import com.example.careernest.ui.NavGraph
import com.example.careernest.ui.theme.CareerNestTheme
import com.example.careernest.ui.components.BottomNavigationApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareerNestTheme {
                val layoutDirection = LocalLayoutDirection.current
                Surface(
                    modifier = Modifier
                        .padding(
                            start = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateStartPadding(layoutDirection),
                            end = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateEndPadding(layoutDirection)
                        )
                ) {
                    LoginScreen( onLoginSuccess = {
                        // This is the required parameter.
                        // For now, we can just print a log message.
                        println("Login was successful! Would navigate now.")
                    })
//                    JobApp()
                }
            }
        }
    }
}

@Composable
fun JobApp() {
    val navController = rememberNavController()
    Surface(color = MaterialTheme.colorScheme.background) {
        BottomNavigationApp(navController = navController)
    }
}

@Preview(showBackground = true)
@Composable
fun JobAppCompactPreview() {
    CareerNestTheme {
        Surface {
            JobApp()
        }
    }
}
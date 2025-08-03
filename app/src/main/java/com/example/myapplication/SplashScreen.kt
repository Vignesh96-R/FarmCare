package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme

class LauncherActivity : ComponentActivity() {
    private val SPLASH_DELAY = 2000L // 2 seconds
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SplashScreen()
                }
            }
        }
        
        // Delay and then navigate to the main screen
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToMainScreen()
        }, SPLASH_DELAY)
    }
    
    private fun navigateToMainScreen() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // Close the splash activity
    }
}

@Composable
fun SplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Plant Disease Detector",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2F5D34)
            ),
            textAlign = TextAlign.Center
        )

        // App logo
        Image(
            painter = painterResource(id = R.drawable.plant_disease),
            contentDescription = "App Logo",
            modifier = Modifier.size(200.dp)
        )
        
//        Spacer(modifier = Modifier.height(24.dp))
        
        // App name

        
//        Spacer(modifier = Modifier.height(16.dp))
        
//        // Loading indicator
//        CircularProgressIndicator(
//            modifier = Modifier.size(48.dp),
//            color = MaterialTheme.colorScheme.primary
//        )
    }
}
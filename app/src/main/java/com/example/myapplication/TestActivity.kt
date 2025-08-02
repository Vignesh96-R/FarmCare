package com.example.myapplication

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class TestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TestScreen()
                }
            }
        }
    }
}

@Composable
fun TestScreen() {
    val context = LocalContext.current
    var testResult by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Plant Disease Detection Test",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                isLoading = true
                testResult = null
                
                // Test model loading and inference
                try {
                    Log.d("TestActivity", "Starting model test...")
                    val classifier = PlantDiseaseClassifier(context)
                    Log.d("TestActivity", "Classifier created successfully")
                    
                    // Create a test bitmap (simple colored square)
                    val testBitmap = Bitmap.createBitmap(224, 224, Bitmap.Config.ARGB_8888)
                    testBitmap.eraseColor(Color.GREEN)
                    Log.d("TestActivity", "Test bitmap created")
                    
                    val result = classifier.classifyPlantDisease(testBitmap)
                    Log.d("TestActivity", "Classification completed")
                    testResult = "Test successful!\n" +
                            "Detected: ${result.label}\n" +
                            "Confidence: ${(result.confidence * 100).toInt()}%\n" +
                            "Total classes: ${result.allProbabilities.size}\n" +
                            "Labels loaded: ${result.allProbabilities.size}"
                    
                    classifier.close()
                    Log.d("TestActivity", "Classifier closed")
                } catch (e: Exception) {
                    testResult = "Test failed: ${e.message}\n\nStack trace:\n${e.stackTraceToString()}"
                    Log.e("TestActivity", "Test failed", e)
                } finally {
                    isLoading = false
                }
            },
            enabled = !isLoading
        ) {
            Text("Test Model")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (isLoading) {
            CircularProgressIndicator()
        }
        
        if (testResult != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = testResult!!,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
} 
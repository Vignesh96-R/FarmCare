package com.example.myapplication

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class PlantDiseaseViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow(PlantDiseaseUiState())
    val uiState: StateFlow<PlantDiseaseUiState> = _uiState.asStateFlow()
    
    private var classifier: PlantDiseaseClassifier? = null
    private var cameraExecutor: ExecutorService? = null
    
    fun initializeClassifier(context: Context) {
        if (classifier == null) {
            classifier = PlantDiseaseClassifier(context)
            cameraExecutor = Executors.newSingleThreadExecutor()
        }
    }
    
    fun classifyImage(bitmap: Bitmap) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isProcessing = true)
                
                classifier?.let { classifier ->
                    val result = classifier.classifyPlantDisease(bitmap)
                    
                    _uiState.value = _uiState.value.copy(
                        classificationResult = result,
                        isProcessing = false,
                        lastProcessedImage = bitmap
                    )
                    
                    Log.d("PlantDiseaseViewModel", "Classification result: ${result.label} (${result.confidence})")
                }
            } catch (e: Exception) {
                Log.e("PlantDiseaseViewModel", "Error classifying image: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    error = "Error classifying image: ${e.message}",
                    isProcessing = false
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun setError(error: String) {
        _uiState.value = _uiState.value.copy(error = error, isProcessing = false)
    }
    
    fun setCameraPermissionGranted(granted: Boolean) {
        _uiState.value = _uiState.value.copy(hasCameraPermission = granted)
    }
    
    fun setCameraProvider(cameraProvider: ProcessCameraProvider?) {
        _uiState.value = _uiState.value.copy(cameraProvider = cameraProvider)
    }
    
    override fun onCleared() {
        super.onCleared()
        classifier?.close()
        cameraExecutor?.shutdown()
    }
}

data class PlantDiseaseUiState(
    val classificationResult: ClassificationResult? = null,
    val isProcessing: Boolean = false,
    val hasCameraPermission: Boolean = false,
    val cameraProvider: ProcessCameraProvider? = null,
    val lastProcessedImage: Bitmap? = null,
    val error: String? = null
) 
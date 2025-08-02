package com.example.myapplication

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

class PlantDiseaseClassifier(private val context: Context) {
    
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()
    private val modelFile = "plant_disease_model.tflite"
    private val labelsFile = "labels.txt"
    
    companion object {
        private const val TAG = "PlantDiseaseClassifier"
        private const val INPUT_SIZE = 224
        private const val NUM_CHANNELS = 3
        private const val NUM_THREADS = 4
    }
    
    init {
        loadModel()
        loadLabels()
    }
    
    private fun loadModel() {
        try {
            val options = Interpreter.Options().apply {
                setNumThreads(NUM_THREADS)
                setUseXNNPACK(true)
            }
            
            val modelPath = modelFile
            val inputStream = context.assets.open(modelPath)
            val modelBytes = inputStream.readBytes()
            inputStream.close()
            
            val modelBuffer = ByteBuffer.allocateDirect(modelBytes.size)
            modelBuffer.put(modelBytes)
            modelBuffer.rewind()
            
            interpreter = Interpreter(modelBuffer, options)
            Log.d(TAG, "Model loaded successfully")
        } catch (e: IOException) {
            Log.e(TAG, "Error loading model: ${e.message}")
            throw RuntimeException("Failed to load TensorFlow Lite model", e)
        }
    }
    
    private fun loadLabels() {
        try {
            val inputStream = context.assets.open(labelsFile)
            val labelsList = mutableListOf<String>()
            inputStream.bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    if (line.isNotBlank()) {
                        labelsList.add(line.trim())
                    }
                }
            }
            labels = labelsList
            Log.d(TAG, "Labels loaded: ${labels.size}")
        } catch (e: IOException) {
            Log.e(TAG, "Error loading labels: ${e.message}")
            // Fallback to hardcoded labels if file loading fails
            labels = listOf(
                "Pepper__bell___Bacterial_spot",
                "Pepper__bell___healthy",
                "Potato___Early_blight",
                "Potato___Late_blight",
                "Potato___healthy",
                "Tomato_Bacterial_spot",
                "Tomato_Early_blight",
                "Tomato_Late_blight",
                "Tomato_Leaf_Mold",
                "Tomato_Septoria_leaf_spot",
                "Tomato_Spider_mites_Two_spotted_spider_mite",
                "Tomato__Target_Spot",
                "Tomato__Tomato_YellowLeaf__Curl_Virus",
                "Tomato__Tomato_mosaic_virus",
                "Tomato_healthy"
            )
            Log.d(TAG, "Using fallback labels: ${labels.size}")
        }
    }
    
    fun classifyPlantDisease(bitmap: Bitmap): ClassificationResult {
        if (interpreter == null) {
            throw RuntimeException("TensorFlow Lite interpreter is not initialized")
        }
        
        val processedBitmap = preprocessImage(bitmap)
        val inputBuffer = convertBitmapToByteBuffer(processedBitmap)
        
        val outputBuffer = Array(1) { FloatArray(labels.size) }
        
        interpreter?.run(inputBuffer, outputBuffer)
        
        val results = outputBuffer[0]
        val maxIndex = results.indices.maxByOrNull { results[it] } ?: 0
        val confidence = results[maxIndex]
        val label = if (maxIndex < labels.size) labels[maxIndex] else "Unknown"
        
        return ClassificationResult(
            label = label,
            confidence = confidence,
            allProbabilities = results.mapIndexed { index, prob ->
                if (index < labels.size) labels[index] to prob else "Unknown" to prob
            }
        )
    }
    
    private fun preprocessImage(bitmap: Bitmap): Bitmap {
        // Resize to model input size
        return Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
    }
    
    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(INPUT_SIZE * INPUT_SIZE * NUM_CHANNELS * 4)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        
        for (pixel in pixels) {
            // Normalize pixel values to [0, 1] range
            byteBuffer.putFloat((pixel shr 16 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel shr 8 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel and 0xFF) / 255.0f)
        }
        
        return byteBuffer
    }
    
    fun close() {
        interpreter?.close()
    }
}

data class ClassificationResult(
    val label: String,
    val confidence: Float,
    val allProbabilities: List<Pair<String, Float>>
) 
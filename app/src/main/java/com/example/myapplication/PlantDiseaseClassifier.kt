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
        private const val FLOAT_SIZE = 4
        
        // Try different input sizes if the default doesn't work
        private const val ALTERNATIVE_INPUT_SIZE = 160
        private const val CALCULATED_INPUT_SIZE = 160 // 196608 / (3 * 4) = 16384, sqrt(16384) = 128, but let's try 160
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
            Log.d(TAG, "Loading model from: $modelPath")
            
            val inputStream = context.assets.open(modelPath)
            val modelBytes = inputStream.readBytes()
            inputStream.close()
            
            Log.d(TAG, "Model file size: ${modelBytes.size} bytes")
            
            // Check if model file is valid
            if (modelBytes.size < 1000) {
                Log.e(TAG, "Model file seems too small, might be corrupted")
                throw RuntimeException("Model file is too small, might be corrupted")
            }
            
            val modelBuffer = ByteBuffer.allocateDirect(modelBytes.size)
            modelBuffer.put(modelBytes)
            modelBuffer.rewind()
            
            interpreter = Interpreter(modelBuffer, options)
            
            // Log model input details
            val inputShape = interpreter?.getInputTensor(0)?.shape()
            val inputType = interpreter?.getInputTensor(0)?.dataType()
            val inputSize = interpreter?.getInputTensor(0)?.numBytes()
            Log.d(TAG, "Model loaded successfully")
            Log.d(TAG, "Input shape: ${inputShape?.contentToString()}")
            Log.d(TAG, "Input type: $inputType")
            Log.d(TAG, "Input size in bytes: $inputSize")
            
            // Validate expected input size
            val expectedInputSize = INPUT_SIZE * INPUT_SIZE * NUM_CHANNELS * FLOAT_SIZE
            Log.d(TAG, "Expected input size: $expectedInputSize bytes")
            
            if (inputSize != null && inputSize != expectedInputSize) {
                Log.w(TAG, "Input size mismatch: model expects $inputSize bytes, we're providing $expectedInputSize bytes")
                
                // Calculate what input size the model actually expects
                val expectedPixels = inputSize / (NUM_CHANNELS * FLOAT_SIZE)
                val expectedSideLength = kotlin.math.sqrt(expectedPixels.toDouble()).toInt()
                Log.d(TAG, "Model likely expects input size: ${expectedSideLength}x${expectedSideLength}")
            }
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
        
        Log.d(TAG, "Input buffer size: ${inputBuffer.capacity()} bytes")
        Log.d(TAG, "Expected size: ${INPUT_SIZE * INPUT_SIZE * NUM_CHANNELS * 4} bytes")
        
        val outputBuffer = Array(1) { FloatArray(labels.size) }
        
        try {
            interpreter?.run(inputBuffer, outputBuffer)
        } catch (e: Exception) {
            Log.e(TAG, "Error running inference: ${e.message}")
            
            // If the error is about buffer size, try with alternative input size
            if (e.message?.contains("196608") == true) {
                Log.d(TAG, "Trying with half-size input format")
                val alternativeBuffer = convertBitmapToByteBufferHalfSize(processedBitmap)
                interpreter?.run(alternativeBuffer, outputBuffer)
            } else if (e.message?.contains("cannot copy") == true) {
                Log.d(TAG, "Trying with different input format")
                val alternativeBuffer = convertBitmapToByteBufferDifferentFormat(processedBitmap)
                interpreter?.run(alternativeBuffer, outputBuffer)
            } else if (e.message?.contains("196608") == true) {
                Log.d(TAG, "Trying with calculated input size: $CALCULATED_INPUT_SIZE")
                val calculatedBitmap = Bitmap.createScaledBitmap(bitmap, CALCULATED_INPUT_SIZE, CALCULATED_INPUT_SIZE, true)
                val calculatedBuffer = convertBitmapToByteBufferCalculated(calculatedBitmap)
                interpreter?.run(calculatedBuffer, outputBuffer)
            } else if (e.message?.contains("602112") == true) {
                Log.d(TAG, "Trying with different input format (half size)")
                val alternativeBuffer = convertBitmapToByteBufferHalfSize(processedBitmap)
                interpreter?.run(alternativeBuffer, outputBuffer)
            } else {
                throw RuntimeException("Failed to run inference: ${e.message}", e)
            }
        }
        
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
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
        Log.d(TAG, "Original bitmap size: ${bitmap.width}x${bitmap.height}")
        Log.d(TAG, "Resized bitmap size: ${resizedBitmap.width}x${resizedBitmap.height}")
        return resizedBitmap
    }
    
    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val expectedSize = INPUT_SIZE * INPUT_SIZE * NUM_CHANNELS * FLOAT_SIZE
        val byteBuffer = ByteBuffer.allocateDirect(expectedSize)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        
        for (pixel in pixels) {
            // Normalize pixel values to [0, 1] range
            byteBuffer.putFloat((pixel shr 16 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel shr 8 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel and 0xFF) / 255.0f)
        }
        
        byteBuffer.rewind()
        
        // Verify buffer size
        if (byteBuffer.capacity() != expectedSize) {
            Log.e(TAG, "Buffer size mismatch: expected $expectedSize, got ${byteBuffer.capacity()}")
        }
        
        return byteBuffer
    }
    
    private fun convertBitmapToByteBufferAlternative(bitmap: Bitmap): ByteBuffer {
        val expectedSize = ALTERNATIVE_INPUT_SIZE * ALTERNATIVE_INPUT_SIZE * NUM_CHANNELS * FLOAT_SIZE
        val byteBuffer = ByteBuffer.allocateDirect(expectedSize)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(ALTERNATIVE_INPUT_SIZE * ALTERNATIVE_INPUT_SIZE)
        bitmap.getPixels(pixels, 0, ALTERNATIVE_INPUT_SIZE, 0, 0, ALTERNATIVE_INPUT_SIZE, ALTERNATIVE_INPUT_SIZE)
        
        for (pixel in pixels) {
            // Normalize pixel values to [0, 1] range
            byteBuffer.putFloat((pixel shr 16 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel shr 8 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel and 0xFF) / 255.0f)
        }
        
        byteBuffer.rewind()
        
        Log.d(TAG, "Alternative buffer size: ${byteBuffer.capacity()} bytes")
        
        return byteBuffer
    }
    
    private fun convertBitmapToByteBufferDifferentFormat(bitmap: Bitmap): ByteBuffer {
        // Try with different normalization or format
        val expectedSize = INPUT_SIZE * INPUT_SIZE * NUM_CHANNELS * FLOAT_SIZE
        val byteBuffer = ByteBuffer.allocateDirect(expectedSize)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        
        for (pixel in pixels) {
            // Try different normalization: [-1, 1] range instead of [0, 1]
            byteBuffer.putFloat(((pixel shr 16 and 0xFF) / 255.0f) * 2 - 1)
            byteBuffer.putFloat(((pixel shr 8 and 0xFF) / 255.0f) * 2 - 1)
            byteBuffer.putFloat(((pixel and 0xFF) / 255.0f) * 2 - 1)
        }
        
        byteBuffer.rewind()
        
        Log.d(TAG, "Different format buffer size: ${byteBuffer.capacity()} bytes")
        
        return byteBuffer
    }
    
    private fun convertBitmapToByteBufferCalculated(bitmap: Bitmap): ByteBuffer {
        val expectedSize = CALCULATED_INPUT_SIZE * CALCULATED_INPUT_SIZE * NUM_CHANNELS * FLOAT_SIZE
        val byteBuffer = ByteBuffer.allocateDirect(expectedSize)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(CALCULATED_INPUT_SIZE * CALCULATED_INPUT_SIZE)
        bitmap.getPixels(pixels, 0, CALCULATED_INPUT_SIZE, 0, 0, CALCULATED_INPUT_SIZE, CALCULATED_INPUT_SIZE)
        
        for (pixel in pixels) {
            // Normalize pixel values to [0, 1] range
            byteBuffer.putFloat((pixel shr 16 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel shr 8 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel and 0xFF) / 255.0f)
        }
        
        byteBuffer.rewind()
        
        Log.d(TAG, "Calculated buffer size: ${byteBuffer.capacity()} bytes")
        
        return byteBuffer
    }
    
    private fun convertBitmapToByteBufferHalfSize(bitmap: Bitmap): ByteBuffer {
        // Try with half the expected size (196608 bytes instead of 602112)
        val expectedSize = 196608
        val byteBuffer = ByteBuffer.allocateDirect(expectedSize)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        // Calculate the input size that would give us 196608 bytes
        val pixelsNeeded = expectedSize / (NUM_CHANNELS * FLOAT_SIZE)
        val sideLength = kotlin.math.sqrt(pixelsNeeded.toDouble()).toInt()
        
        Log.d(TAG, "Calculated side length for 196608 bytes: $sideLength")
        
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, sideLength, sideLength, true)
        val pixels = IntArray(sideLength * sideLength)
        resizedBitmap.getPixels(pixels, 0, sideLength, 0, 0, sideLength, sideLength)
        
        for (pixel in pixels) {
            // Normalize pixel values to [0, 1] range
            byteBuffer.putFloat((pixel shr 16 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel shr 8 and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel and 0xFF) / 255.0f)
        }
        
        byteBuffer.rewind()
        
        Log.d(TAG, "Half-size buffer size: ${byteBuffer.capacity()} bytes, input size: ${sideLength}x${sideLength}")
        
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
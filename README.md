# Plant Disease Detection Android App

This Android application uses TensorFlow Lite to detect plant leaf diseases in real-time using the device camera. The app is designed to work offline and can identify various plant diseases from the PlantVillage dataset.

## Features

- **Real-time Camera Detection**: Uses the device camera to capture and analyze plant leaves
- **Offline Processing**: All processing is done locally on the device using TensorFlow Lite
- **Multiple Disease Detection**: Can identify 15 different plant diseases and healthy conditions
- **Confidence Scoring**: Shows confidence levels for predictions
- **Modern UI**: Built with Jetpack Compose for a modern, responsive interface

## Supported Plant Diseases

The app can detect the following conditions:

### Pepper Plants
- Bacterial spot
- Healthy

### Potato Plants
- Early blight
- Late blight
- Healthy

### Tomato Plants
- Bacterial spot
- Early blight
- Late blight
- Leaf Mold
- Septoria leaf spot
- Spider mites (Two-spotted spider mite)
- Target Spot
- Tomato Yellow Leaf Curl Virus
- Tomato mosaic virus
- Healthy

## Technical Details

### Model Information
- **Model Type**: Convolutional Neural Network (CNN)
- **Framework**: TensorFlow Lite
- **Input Size**: 224x224 pixels
- **Output**: 15 classes (diseases + healthy conditions)
- **Optimization**: XNNPACK enabled for better performance

### Architecture
- **Frontend**: Jetpack Compose
- **Camera**: CameraX API
- **ML**: TensorFlow Lite
- **State Management**: ViewModel with StateFlow
- **Permissions**: Runtime camera permissions

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd MyApplication
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to the project directory and select it

3. **Build and Run**
   - Connect an Android device or start an emulator
   - Click "Run" in Android Studio
   - Grant camera permissions when prompted

## Usage

1. **Launch the App**: Open the Plant Disease Detector app
2. **Grant Permissions**: Allow camera access when prompted
3. **Point Camera**: Point the camera at a plant leaf
4. **View Results**: The app will display the detected disease and confidence level
5. **Real-time Analysis**: The app continuously analyzes the camera feed

## File Structure

```
app/src/main/
├── assets/
│   ├── plant_disease_model.tflite    # TensorFlow Lite model
│   └── labels.txt                    # Disease labels
├── java/com/example/myapplication/
│   ├── MainActivity.kt               # Main activity
│   ├── PlantDiseaseClassifier.kt     # ML classifier
│   ├── PlantDiseaseViewModel.kt      # ViewModel
│   ├── CameraComponent.kt            # Camera UI
│   └── TestActivity.kt               # Test activity
└── res/
    └── values/
        └── strings.xml               # App strings
```

## Dependencies

The app uses the following key dependencies:

- **TensorFlow Lite**: `org.tensorflow:tensorflow-lite:2.14.0`
- **CameraX**: `androidx.camera:camera-core:1.3.1`
- **Jetpack Compose**: `androidx.compose.material3`
- **Lifecycle**: `androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0`

## Performance Considerations

- The app uses XNNPACK optimization for better inference speed
- Image analysis is performed on a background thread
- The camera preview is optimized for real-time processing
- Model input is resized to 224x224 for consistent processing

## Troubleshooting

### Common Issues

1. **Camera Permission Denied**
   - Go to Settings > Apps > Plant Disease Detector > Permissions
   - Enable Camera permission

2. **Model Loading Error**
   - Ensure `plant_disease_model.tflite` is in the assets folder
   - Check that `labels.txt` is present in assets

3. **Poor Detection Accuracy**
   - Ensure good lighting conditions
   - Point camera directly at the plant leaf
   - Keep the leaf centered in the frame
   - Avoid shadows and reflections

### Testing

Use the TestActivity to verify model loading and basic functionality:
- Navigate to TestActivity in the app
- Click "Test Model" to verify TensorFlow Lite integration
- Check the console logs for detailed error information

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- PlantVillage dataset for training data
- TensorFlow team for TensorFlow Lite
- Google for CameraX and Jetpack Compose 
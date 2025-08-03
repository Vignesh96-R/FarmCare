# Plant Disease Detection App

A modern Android application that uses TensorFlow Lite to detect plant diseases in three specific crops: **Potato**, **Tomato**, and **Pepper Bell**.

## 🌱 Features

### Enhanced UI/UX
- **Modern Material Design 3** interface with smooth animations
- **Crop-specific icons** (🥔 Potato, 🍅 Tomato, 🌶️ Pepper Bell)
- **Real-time camera preview** with rounded corners and elevation
- **Animated result cards** with detailed disease information
- **Progress indicators** and loading states
- **Error handling** with dismissible error cards

### Disease Detection
- **15 different disease categories** across 3 crops
- **Detailed disease information** including:
  - Symptoms description
  - Cause identification
  - Prevention methods
  - Treatment recommendations
  - Mineral requirements
  - Severity levels (LOW, MEDIUM, HIGH, CRITICAL)

### Supported Crops and Diseases

#### 🥔 Potato
- **Early Blight** - Concentric dark spots on older leaves
- **Late Blight** - Brown-black leaf spots and tuber rot (CRITICAL)
- **Healthy** - Vigorous foliage with no discoloration

#### 🍅 Tomato
- **Bacterial Spot** - Small brown leaf spots and black specks on fruit
- **Early Blight** - Dark concentric rings on older leaves
- **Late Blight** - Water-soaked grayish-black lesions (CRITICAL)
- **Leaf Mold** - Yellow spots with fuzzy mold underneath
- **Septoria Leaf Spot** - Tiny dark spots with light centers
- **Spider Mites** - Yellow stippling and webbing on leaves
- **Target Spot** - Circular lesions with yellow halos
- **Tomato Yellow Leaf Curl Virus** - Yellowing, curling leaves (CRITICAL)
- **Tomato Mosaic Virus** - Distorted, mottled leaves
- **Healthy** - Rich green leaves, uniform fruit growth

#### 🌶️ Pepper Bell
- **Bacterial Spot** - Small, dark, water-soaked lesions
- **Healthy** - Firm, vibrant fruits and lush green foliage

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24 or higher
- Kotlin 1.8+

### Installation
1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle files
4. Build and run the application

### Usage
1. **Grant camera permission** when prompted
2. **Capture an image** using the camera button
3. **Upload an image** from gallery using the upload button
4. **View detailed results** including:
   - Disease name and crop type
   - Confidence percentage with progress bar
   - Severity level indicator
   - Comprehensive disease information
   - Alternative diagnoses

## 🛠️ Technical Details

### Architecture
- **MVVM Pattern** with ViewModel and StateFlow
- **Jetpack Compose** for modern UI
- **CameraX** for camera functionality
- **TensorFlow Lite** for ML inference

### Key Components
- `ImprovedCameraComponent.kt` - Main UI with enhanced design
- `DiseaseInfo.kt` - Disease database and information
- `PlantDiseaseClassifier.kt` - ML model inference
- `PlantDiseaseViewModel.kt` - Business logic and state management

### Dependencies
- **TensorFlow Lite** for machine learning
- **CameraX** for camera functionality
- **Jetpack Compose** for UI
- **Material Design 3** for modern styling

## 📱 Screenshots

The app features:
- **Clean header** with app title and crop icons
- **Camera preview** with rounded corners and elevation
- **Modern buttons** with icons and proper spacing
- **Detailed result cards** with disease information
- **Severity indicators** with color coding
- **Information cards** for symptoms, causes, prevention, treatment, and minerals

## 🔧 Customization

### Adding New Diseases
1. Update the `DiseaseDatabase` in `DiseaseInfo.kt`
2. Add corresponding labels to `labels.txt`
3. Retrain the TensorFlow model if needed

### UI Customization
- Modify colors in `DiseaseDatabase.getSeverityColor()`
- Update crop icons in `DiseaseDatabase.getCropIcon()`
- Customize card styles in the Compose components

## 📄 License

This project is licensed under the MIT License.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request. 
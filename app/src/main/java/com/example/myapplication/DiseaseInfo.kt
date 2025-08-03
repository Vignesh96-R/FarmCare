package com.example.myapplication

data class DiseaseInfo(
    val name: String,
    val crop: String,
    val symptoms: String,
    val cause: String,
    val prevention: String,
    val treatment: String,
    val minerals: String,
    val severity: DiseaseSeverity = DiseaseSeverity.MEDIUM
)

enum class DiseaseSeverity {
    LOW, MEDIUM, HIGH, CRITICAL
}

object DiseaseDatabase {
    val diseases = mapOf(
        // Pepper Bell Diseases
        "Pepper bell Bacterial spot" to DiseaseInfo(
            name = "Bacterial Spot",
            crop = "Pepper Bell",
            symptoms = "Small, dark, water-soaked lesions on leaves and fruit",
            cause = "Xanthomonas bacteria",
            prevention = "Use disease-free seeds and avoid overhead watering",
            treatment = "Copper-based sprays",
            minerals = "Calcium deficiency can worsen symptoms",
            severity = DiseaseSeverity.HIGH
        ),
        "Pepper bell healthy" to DiseaseInfo(
            name = "Healthy",
            crop = "Pepper Bell",
            symptoms = "Firm, vibrant fruits and lush green foliage",
            cause = "No disease",
            prevention = "Maintain balanced NPK fertilizer and good airflow",
            treatment = "No treatment needed",
            minerals = "Balanced nutrition",
            severity = DiseaseSeverity.LOW
        ),
        
        // Potato Diseases
        "Potato Early blight" to DiseaseInfo(
            name = "Early Blight",
            crop = "Potato",
            symptoms = "Concentric dark spots on older leaves",
            cause = "Alternaria solani",
            prevention = "Crop rotation",
            treatment = "Fungicides like chlorothalonil",
            minerals = "Low potassium and nitrogen increase susceptibility",
            severity = DiseaseSeverity.MEDIUM
        ),
        "Potato Late blight" to DiseaseInfo(
            name = "Late Blight",
            crop = "Potato",
            symptoms = "Brown-black leaf spots and tuber rot",
            cause = "Phytophthora infestans",
            prevention = "Use resistant varieties",
            treatment = "Systemic fungicides",
            minerals = "Deficiency in calcium and manganese increases risk",
            severity = DiseaseSeverity.CRITICAL
        ),
        "Potato healthy" to DiseaseInfo(
            name = "Healthy",
            crop = "Potato",
            symptoms = "Vigorous foliage with no discoloration or lesions; tubers are clean",
            cause = "No disease",
            prevention = "Regular irrigation and nutrient-rich soil",
            treatment = "No treatment needed",
            minerals = "Balanced nutrition",
            severity = DiseaseSeverity.LOW
        ),
        
        // Tomato Diseases
        "Tomato Bacterial spot" to DiseaseInfo(
            name = "Bacterial Spot",
            crop = "Tomato",
            symptoms = "Small brown leaf spots and black specks on fruit",
            cause = "Xanthomonas species",
            prevention = "Avoid wet foliage and rotate crops",
            treatment = "Copper fungicides",
            minerals = "Low calcium may worsen symptoms",
            severity = DiseaseSeverity.HIGH
        ),
        "Tomato Early blight" to DiseaseInfo(
            name = "Early Blight",
            crop = "Tomato",
            symptoms = "Dark concentric rings on older leaves",
            cause = "Alternaria solani",
            prevention = "Use mulch and prune lower leaves",
            treatment = "Fungicide application",
            minerals = "Nitrogen deficiency weakens resistance",
            severity = DiseaseSeverity.MEDIUM
        ),
        "Tomato Late blight" to DiseaseInfo(
            name = "Late Blight",
            crop = "Tomato",
            symptoms = "Water-soaked grayish-black lesions on leaves and fruit",
            cause = "Phytophthora infestans",
            prevention = "Avoid overhead watering",
            treatment = "Fungicides like mancozeb",
            minerals = "Low potassium and calcium increase severity",
            severity = DiseaseSeverity.CRITICAL
        ),
        "Tomato Leaf Mold" to DiseaseInfo(
            name = "Leaf Mold",
            crop = "Tomato",
            symptoms = "Yellow spots on upper leaves, fuzzy mold underneath",
            cause = "Passalora fulva",
            prevention = "Ensure air circulation",
            treatment = "Use sulfur-based fungicides",
            minerals = "High humidity is the main factor, not minerals",
            severity = DiseaseSeverity.MEDIUM
        ),
        "Tomato Septoria leaf spot" to DiseaseInfo(
            name = "Septoria Leaf Spot",
            crop = "Tomato",
            symptoms = "Tiny dark spots with light centers on older leaves",
            cause = "Septoria lycopersici",
            prevention = "Rotate crops",
            treatment = "Remove infected leaves, apply fungicides",
            minerals = "Nitrogen stress may exacerbate infection",
            severity = DiseaseSeverity.MEDIUM
        ),
        "Tomato Spider mites Two spotted spider mite" to DiseaseInfo(
            name = "Spider Mites (Two-Spotted)",
            crop = "Tomato",
            symptoms = "Mites suck sap, causing yellow stippling and webbing on leaves",
            cause = "Spider mites",
            prevention = "Maintain humidity and introduce natural predators",
            treatment = "Neem oil or miticides",
            minerals = "No direct mineral cause, but drought stress worsens outbreaks",
            severity = DiseaseSeverity.MEDIUM
        ),
        "Tomato Target Spot" to DiseaseInfo(
            name = "Target Spot",
            crop = "Tomato",
            symptoms = "Circular lesions with yellow halos on leaves and fruit",
            cause = "Corynespora cassiicola",
            prevention = "Avoid overhead watering",
            treatment = "Apply fungicides like chlorothalonil",
            minerals = "Poor nutrition, especially low potassium, may worsen symptoms",
            severity = DiseaseSeverity.MEDIUM
        ),
        "Tomato Tomato YellowLeaf Curl Virus" to DiseaseInfo(
            name = "Tomato Yellow Leaf Curl Virus (TYLCV)",
            crop = "Tomato",
            symptoms = "Yellowing, curling of leaves, and stunted growth",
            cause = "Virus spread by whiteflies",
            prevention = "Control whiteflies with netting",
            treatment = "No cure, remove infected plants",
            minerals = "Nutritional stress worsens outcomes",
            severity = DiseaseSeverity.CRITICAL
        ),
        "Tomato Tomato mosaic virus" to DiseaseInfo(
            name = "Tomato Mosaic Virus (ToMV)",
            crop = "Tomato",
            symptoms = "Distorted, mottled leaves and reduced yield",
            cause = "Virus spread by contact",
            prevention = "Sanitize tools and hands",
            treatment = "No cure, destroy affected plants",
            minerals = "Balanced fertilization helps resistance",
            severity = DiseaseSeverity.HIGH
        ),
        "Tomato healthy" to DiseaseInfo(
            name = "Healthy",
            crop = "Tomato",
            symptoms = "Rich green leaves, uniform fruit growth, and no signs of pests or disease",
            cause = "No disease",
            prevention = "Proper spacing, watering, and full-spectrum mineral feeding",
            treatment = "No treatment needed",
            minerals = "Balanced nutrition",
            severity = DiseaseSeverity.LOW
        )
    )
    
    fun getDiseaseInfo(label: String): DiseaseInfo? {
        return diseases[label]
    }
    
    fun getCropIcon(crop: String): String {
        return when (crop.lowercase()) {
            "pepper bell" -> "🌶️"
            "potato" -> "🥔"
            "tomato" -> "🍅"
            else -> "🌱"
        }
    }
    
    fun getSeverityColor(severity: DiseaseSeverity): androidx.compose.ui.graphics.Color {
        return when (severity) {
            DiseaseSeverity.LOW -> androidx.compose.ui.graphics.Color(0xFF4CAF50) // Green
            DiseaseSeverity.MEDIUM -> androidx.compose.ui.graphics.Color(0xFFFF9800) // Orange
            DiseaseSeverity.HIGH -> androidx.compose.ui.graphics.Color(0xFFF44336) // Red
            DiseaseSeverity.CRITICAL -> androidx.compose.ui.graphics.Color(0xFF9C27B0) // Purple
        }
    }
} 
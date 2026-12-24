package com.example.domain

import kotlin.math.pow
import kotlin.math.sqrt

object SriLankanCities {
    val all: List<SriLankanCity> = listOf(
        SriLankanCity("colombo", "Colombo", "කොළඹ", "கொழும்பு", 6.9271, 79.8612),
        SriLankanCity("kandy", "Kandy", "මහනුවර", "கண்டி", 7.2906, 80.6337),
        SriLankanCity("galle", "Galle", "ගාල්ල", "காலி", 6.0535, 80.2210),
        SriLankanCity("jaffna", "Jaffna", "යාපනය", "யாழ்ப்பாணம்", 9.6615, 80.0255),
        SriLankanCity("anuradhapura", "Anuradhapura", "අනුරාධපුරය", "அனுராதபுரம்", 8.3114, 80.4037),
        SriLankanCity("nuwara_eliya", "Nuwara Eliya", "නුවරඑළිය", "நுவரெலியா", 6.9497, 80.7891),
        SriLankanCity("trincomalee", "Trincomalee", "ත්‍රිකුණාමලය", "திருகோணமலை", 8.5874, 81.2152),
        SriLankanCity("batticaloa", "Batticaloa", "මඩකලපුව", "மட்டக்களப்பு", 7.7310, 81.6747),
        SriLankanCity("kurunegala", "Kurunegala", "කුරුණෑගල", "குருநாகல்", 7.4863, 80.3647),
        SriLankanCity("matara", "Matara", "මාතර", "மாத்தறை", 5.9549, 80.5550),
        SriLankanCity("ratnapura", "Ratnapura", "රත්නපුර", "இரத்தினபுரி", 6.7056, 80.3847),
        SriLankanCity("badulla", "Badulla", "බදුල්ල", "பதுளை", 6.9934, 81.0550)
    )

    fun byId(id: String): SriLankanCity = all.firstOrNull { it.id == id } ?: all.first()

    fun nearestCity(lat: Double, lon: Double): SriLankanCity =
        all.minByOrNull { sqrt((it.lat - lat).pow(2) + (it.lon - lon).pow(2)) } ?: all.first()
}

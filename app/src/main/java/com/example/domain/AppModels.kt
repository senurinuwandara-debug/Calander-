package com.example.domain

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String) {
    ENGLISH("en", "English", "English"),
    SINHALA("si", "Sinhala", "සිංහල"),
    TAMIL("ta", "Tamil", "தமிழ்");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class AppThemeMode(val id: String, val label: String) {
    PREMIUM("premium", "Royal Ceylon"),
    LIGHT("light", "Ivory Light"),
    DARK("dark", "Midnight Dark"),
    COLORFUL("colorful", "Ceylon Teal"),
    GLASS("glass", "Glass Aurora"),
    NATURE("nature", "Kandyan Green"),
    FESTIVAL("festival", "Festival Glow");

    companion object {
        fun fromId(id: String): AppThemeMode = entries.firstOrNull { it.id == id } ?: PREMIUM
    }
}

enum class ClockStyle(val id: String, val label: String) {
    CELESTIAL_3D("3d", "3D Celestial"),
    NEON("neon", "Neon Glow"),
    GLASS("glass", "Glass Frost"),
    MINIMAL("minimal", "Minimal"),
    COLORFUL("colorful", "Colorful"),
    ANALOG("analog", "Classic Analog");

    companion object {
        fun fromId(id: String): ClockStyle = entries.firstOrNull { it.id == id } ?: CELESTIAL_3D
    }
}

enum class CalendarViewMode { MONTH, WEEK, DAY, YEAR }

enum class PhotoCategory(val id: String, val labelEn: String, val labelSi: String, val labelTa: String) {
    ALL("all", "All", "සියල්ල", "அனைத்தும்"),
    AVURUDU("avurudu", "Avurudu", "අවුරුදු", "புத்தாண்டு"),
    VESAK("vesak", "Vesak", "වෙසක්", "வெசாக்"),
    POSON("poson", "Poson", "පොසොන්", "பொசன்"),
    ESALA("esala", "Esala Perahera", "ඇසළ පෙරහැර", "எசல பெரஹரா"),
    DEEPAVALI("deepavali", "Deepavali", "දීපවාලි", "தீபாவளி"),
    PONGAL("pongal", "Thai Pongal", "තෛපොංගල්", "தைப்பொங்கல்"),
    CHRISTMAS("christmas", "Christmas", "නත්තල්", "கிறிஸ்துமஸ்"),
    SPECIAL("special", "Special Days", "විශේෂ දින", "சிறப்பு நாட்கள்");

    fun localized(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> labelSi
        AppLanguage.TAMIL -> labelTa
        AppLanguage.ENGLISH -> labelEn
    }
}

data class SriLankanCity(
    val id: String,
    val nameEn: String,
    val nameSi: String,
    val nameTa: String,
    val lat: Double,
    val lon: Double
) {
    fun localized(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> nameSi
        AppLanguage.TAMIL -> nameTa
        AppLanguage.ENGLISH -> nameEn
    }
}

data class MoonPhaseInfo(
    val phaseFraction: Double, // 0.0 new, 0.5 full
    val illuminationPercent: Int,
    val nameEn: String,
    val nameSi: String,
    val nameTa: String
) {
    fun localized(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> nameSi
        AppLanguage.TAMIL -> nameTa
        AppLanguage.ENGLISH -> nameEn
    }
}

data class SolarTimes(
    val sunriseText: String,
    val sunsetText: String,
    val daylightProgress: Float
)

data class CountdownBreakdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isPast: Boolean
)

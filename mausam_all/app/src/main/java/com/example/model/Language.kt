package com.example.model

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val scriptSample: String
) {
    ENGLISH("en", "English", "English", "Weather Personalized"),
    HINDI("hi", "हिन्दी", "Hindi", "मौसम आपके लिए"),
    BENGALI("bn", "বাংলা", "Bengali", "আবহাওয়া পূর্বাভাস"),
    ASSAMESE("as", "অসমীয়া", "Assamese", "বতৰৰ বতৰা"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati", "હવામાન આગાહી"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "ಹವಾಮಾನ ಮುನ್ಸೂಚನೆ"),
    MARATHI("mr", "मराठी", "Marathi", "हवामान अंदाज"),
    MALAYALAM("ml", "മലയാളം", "Malayalam", "കാലാവസ്ഥ"),
    TAMIL("ta", "தமிழ்", "Tamil", "வானிலை அறிக்கை"),
    TELUGU("te", "తెలుగు", "Telugu", "వాతావరణం"),
    ODIA("or", "ଓଡ଼ିଆ", "Odia", "ପାଣିପାଗ ସୂଚନା"),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi", "ਮੌਸਮ ਜਾਣਕਾਰੀ"),
    URDU("ur", "اردو", "Urdu", "موسم کی تفصیلات");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}

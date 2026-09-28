package com.example.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.ai.GeminiContent
import com.example.data.ai.GeminiGenerateRequest
import com.example.data.ai.GeminiGenerationConfig
import com.example.data.ai.GeminiPart
import com.example.data.ai.GeminiRetrofitClient
import com.example.model.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

interface TranslationRepository {
    suspend fun translateText(text: String, targetLanguageCode: String): String
    suspend fun translateMap(texts: Map<String, String>, targetLanguageCode: String): Map<String, String>
    fun getCachedTranslation(text: String, targetLanguageCode: String): String?
    fun getCoreUiTranslations(targetLanguageCode: String): Map<String, String>
}

class TranslationRepositoryImpl : TranslationRepository {

    private val tag = "TranslationRepository"
    private val cache = ConcurrentHashMap<String, String>()

    override suspend fun translateText(text: String, targetLanguageCode: String): String = withContext(Dispatchers.IO) {
        if (text.isBlank() || targetLanguageCode.equals("en", ignoreCase = true)) {
            return@withContext text
        }

        val cacheKey = "${targetLanguageCode.lowercase()}_$text"
        cache[cacheKey]?.let { return@withContext it }

        // Check offline fallback dictionaries first for speed
        val offlineMatch = getOfflineTranslation(text, targetLanguageCode)
        if (offlineMatch != null) {
            cache[cacheKey] = offlineMatch
            return@withContext offlineMatch
        }

        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        val hasRealApiKey = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"

        if (hasRealApiKey) {
            try {
                val languageName = AppLanguage.fromCode(targetLanguageCode).englishName
                val prompt = "Translate the following weather app text into $languageName ($targetLanguageCode). Return ONLY the exact translated text without quotes or explanations.\nText: $text"
                
                val request = GeminiGenerateRequest(
                    contents = listOf(
                        GeminiContent(role = "user", parts = listOf(GeminiPart(text = prompt)))
                    ),
                    systemInstruction = GeminiContent(
                        parts = listOf(GeminiPart(text = "You are a precise translator for an Indian regional weather app. Translate accurately into native script without changing intent."))
                    ),
                    generationConfig = GeminiGenerationConfig(
                        temperature = 0.2f,
                        topP = 0.95f,
                        maxOutputTokens = 200
                    )
                )

                val response = GeminiRetrofitClient.service.generateContent(apiKey, request)
                val translated = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()

                if (!translated.isNullOrBlank()) {
                    cache[cacheKey] = translated
                    return@withContext translated
                }
            } catch (e: Exception) {
                Log.w(tag, "Gemini Translation API call failed, using fallback: ${e.message}")
            }
        }

        text
    }

    override suspend fun translateMap(
        texts: Map<String, String>,
        targetLanguageCode: String
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val result = mutableMapOf<String, String>()
        for ((key, value) in texts) {
            result[key] = translateText(value, targetLanguageCode)
        }
        result
    }

    override fun getCachedTranslation(text: String, targetLanguageCode: String): String? {
        val cacheKey = "${targetLanguageCode.lowercase()}_$text"
        return cache[cacheKey] ?: getOfflineTranslation(text, targetLanguageCode)
    }

    override fun getCoreUiTranslations(targetLanguageCode: String): Map<String, String> {
        val code = targetLanguageCode.lowercase()

        val baseMap = mapOf(
            "select_language" to getOfflineTranslation("Select Language", code)!!,
            "choose_language_desc" to getOfflineTranslation("Choose your preferred Indian regional language", code)!!,
            "continue" to getOfflineTranslation("Continue", code)!!,
            "save_language" to getOfflineTranslation("Save Language", code)!!,
            "weather_forecast" to getOfflineTranslation("Weather Forecast", code)!!,
            "air_quality" to getOfflineTranslation("Air Quality", code)!!,
            "weather_alerts" to getOfflineTranslation("Weather Alerts", code)!!,
            "my_profile" to getOfflineTranslation("My Profile", code)!!,
            "home" to getOfflineTranslation("Home", code)!!,
            "settings" to getOfflineTranslation("Settings", code)!!
        )
        return baseMap
    }

    private fun getOfflineTranslation(text: String, langCode: String): String? {
        val code = langCode.lowercase()
        return when (text.trim()) {
            "Select Language" -> when (code) {
                "hi" -> "भाषा चुनें"
                "bn" -> "ভাষা নির্বাচন করুন"
                "as" -> "ভাষা বাছনি কৰক"
                "gu" -> "ભાષા પસંદ કરો"
                "kn" -> "ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ"
                "mr" -> "भाषा निवडा"
                "ml" -> "ഭാഷ തിരഞ്ഞെടുക്കുക"
                "ta" -> "மொழியைத் தேர்ந்தெடுக்கவும்"
                "te" -> "భాషను ఎంచుకోండి"
                "or" -> "ଭାଷା ବାଛନ୍ତୁ"
                "pa" -> "ਭਾਸ਼ਾ ਚੁਣੋ"
                "ur" -> "زبان منتخب کریں"
                else -> "Select Language"
            }
            "Choose your preferred Indian regional language" -> when (code) {
                "hi" -> "अपनी पसंदीदा भारतीय क्षेत्रीय भाषा चुनें"
                "bn" -> "আপনার পছন্দের ভারতীয় আঞ্চলিক ভাষা চয়ন করুন"
                "as" -> "আপোনাৰ পছন্দৰ ভাৰতীয় আঞ্চলিক ভাষা বাছক"
                "gu" -> "તમારી પસંદગીની ભારતીય પ્રાદેશિક ભાષા પસંદ કરો"
                "kn" -> "ನಿಮ್ಮ ಆದ್ಯತೆಯ ಭಾರತೀಯ ಪ್ರಾದೇಶಿಕ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ"
                "mr" -> "तुमची आवडती भारतीय प्रादेशिक भाषा निवडा"
                "ml" -> "നിങ്ങൾക്ക് ഇഷ്ടമുള്ള ഭാരതീയ പ്രാദേശിക ഭാഷ തിരഞ്ഞെടുക്കുക"
                "ta" -> "உங்களுக்கு விருப்பமான இந்திய மாநில மொழியைத் தேர்ந்தெடுக்கவும்"
                "te" -> "మీకు ఇష్టమైన భారతీయ ప్రాంతీయ భాషను ఎంచుకోండి"
                "or" -> "ଆପଣଙ୍କର ପସନ୍ଦର ଭାରତୀୟ ଆଞ୍ଚଳିକ ଭାଷା ବାଛନ୍ତୁ"
                "pa" -> "ਆਪਣੀ ਪਸੰਦੀਦਾ ਭਾਰਤੀ ਖੇਤਰੀ ਭਾਸ਼ਾ ਚੁਣੋ"
                "ur" -> "اپنی پسندیدہ ہندوستانی علاقائی زبان منتخب کریں"
                else -> "Choose your preferred Indian regional language"
            }
            "Choose your preferred regional language for all weather forecasts and alerts." -> when (code) {
                "hi" -> "सभी मौसम पूर्वानुमानों और अलर्ट के लिए अपनी पसंदीदा भाषा चुनें।"
                "bn" -> "সমস্ত আবহাওয়ার পূর্বাভাস এবং সতর্কতার জন্য আপনার পছন্দের আঞ্চলিক ভাষা চয়ন করুন।"
                "as" -> "সকলো বতৰৰ পূৰ্বাভাস আৰু সতৰ্কবাৰ্তাৰ বাবে আপোনাৰ পছন্দৰ ভাষা বাছক।"
                "gu" -> "તમામ હવામાનની આગાહી અને ચેતવણીઓ માટે તમારી પસંદગીની પ્રાદેશિક ભાષા પસંદ કરો."
                "kn" -> "ಎಲ್ಲಾ ಹವಾಮಾನ ಮುನ್ಸೂಚನೆಗಳು ಮತ್ತು ಎಚ್ಚರಿಕೆಗಳಿಗಾಗಿ ನಿಮ್ಮ ಆದ್ಯತೆಯ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ."
                "mr" -> "सर्व हवामान अंदाज आणि अलर्टसाठी तुमची आवडती प्रादेशिक भाषा निवडा."
                "ml" -> "എല്ലാ കാലാവസ്ഥാ പ്രവചന ലഭ്യതകൾക്കും മുന്നറിയിപ്പുകൾക്കുമായി നിങ്ങളുടെ ഭാഷ തിരഞ്ഞെടുക്കുക."
                "ta" -> "அனைத்து வானிலை கணிப்புகளுக்கும் எச்சரிக்கைகளுக்கும் உங்கள் மொழியைத் தேர்ந்தெடுக்கவும்."
                "te" -> "అన్ని వాతావరణ అంచనాలు మరియు హెచ్చరికల కోసం మీ ప్రాధాన్యత ప్రాంతీయ భాషను ఎంచుకోండి."
                "or" -> "ସମସ୍ତ ପାଣିପାଗ ସୂଚନା ଏବଂ ଆଲର୍ଟ ପାଇଁ ଆପଣଙ୍କର ପସନ୍ଦର ଆଞ୍ଚଳିକ ଭାଷା ବାଛନ୍ତୁ।"
                "pa" -> "ਸਾਰੇ ਮੌਸਮ ਦੇ ਪੂਰਵ-ਅਨੁਮਾਨਾਂ ਅਤੇ ਅਲਰਟਾਂ ਲਈ ਆਪਣੀ ਪਸੰਦੀਦਾ ਭਾਸ਼ਾ ਚੁਣੋ।"
                "ur" -> "تمام موسم کی پیشگوئیوں اور الرٹس کے لیے اپنی پسندیدہ علاقائی زبان منتخب کریں۔"
                else -> "Choose your preferred regional language for all weather forecasts and alerts."
            }
            "Continue" -> when (code) {
                "hi" -> "आगे बढ़ें"
                "bn" -> "এগিয়ে যান"
                "as" -> "আগলৈ যাওক"
                "gu" -> "આગળ વધો"
                "kn" -> "ಮುಂದುವರಿಯಿರಿ"
                "mr" -> "पुढे जा"
                "ml" -> "തുടരുക"
                "ta" -> "தொடரவும்"
                "te" -> "కొనసాగించండి"
                "or" -> "ଆଗକୁ ବଢ଼ନ୍ତୁ"
                "pa" -> "ਜਾਰੀ ਰੱਖੋ"
                "ur" -> "جاری رکھیں"
                else -> "Continue"
            }
            "Save Language" -> when (code) {
                "hi" -> "भाषा सहेजें"
                "bn" -> "ভাষা সংরক্ষণ করুন"
                "as" -> "ভাষা সংৰক্ষণ কৰক"
                "gu" -> "ભાષા સાચવો"
                "kn" -> "ಭಾಷೆಯನ್ನು ಉಳಿಸಿ"
                "mr" -> "भाषा जतन करा"
                "ml" -> "ഭാഷ സൂക്ഷിക്കുക"
                "ta" -> "மொழியைச் சேமிக்கவும்"
                "te" -> "భాషను సేవ్ చేయండి"
                "or" -> "ଭାଷା ସଂରକ୍ଷଣ କରନ୍ତୁ"
                "pa" -> "ਭਾਸ਼ਾ ਸੰਭਾਲੋ"
                "ur" -> "زبان محفوظ کریں"
                else -> "Save Language"
            }
            "Weather Forecast" -> when (code) {
                "hi" -> "मौसम पूर्वानुमान"
                "bn" -> "আবহাওয়া পূর্বাভাস"
                "as" -> "বতৰৰ পূৰ্বাভাস"
                "gu" -> "હવામાન આગાહી"
                "kn" -> "ಹವಾಮಾನ ಮುನ್ಸೂಚನೆ"
                "mr" -> "हवामान अंदाज"
                "ml" -> "കാലാവസ്ഥാ പ്രവചനം"
                "ta" -> "வானிலை கணிப்பு"
                "te" -> "వాతావరణ అంచనా"
                "or" -> "ପାଣିପାଗ ସୂଚନା"
                "pa" -> "ਮੌਸਮ ਭਵਿੱਖਬਾਣੀ"
                "ur" -> "موسم کی پیشگوئی"
                else -> "Weather Forecast"
            }
            "Air Quality" -> when (code) {
                "hi" -> "वायु गुणवत्ता"
                "bn" -> "বায়ুর গুণমান"
                "as" -> "বায়ুৰ গুণমান"
                "gu" -> "હવાની ગુણવત્તા"
                "kn" -> "ವಾಯು ಗುಣಮಟ್ಟ"
                "mr" -> "हवेची गुणवत्ता"
                "ml" -> "വായു ഗുണനിലവാരം"
                "ta" -> "காற்றின் தரம்"
                "te" -> "గాలి నాణ్యత"
                "or" -> "ବାୟୁ ଗୁଣବତ୍ତା"
                "pa" -> "ਹਵਾ ਦੀ ਗੁਣਵੱਤਾ"
                "ur" -> "ہوا کی کوالٹی"
                else -> "Air Quality"
            }
            "Weather Alerts" -> when (code) {
                "hi" -> "मौसम अलर्ट"
                "bn" -> "আবহাওয়া সতর্কতা"
                "as" -> "বতৰৰ সতৰ্কতা"
                "gu" -> "હવામાન ચેતવણીઓ"
                "kn" -> "ಹವಾಮಾನ ಎಚ್ಚರಿಕೆಗಳು"
                "mr" -> "हवामान इशारे"
                "ml" -> "കാലാവസ്ഥാ മുന്നറിയിപ്പുകൾ"
                "ta" -> "வானிலை எச்சரிக்கைகள்"
                "te" -> "వాతావరణ హెచ్చరికలు"
                "or" -> "ପାଣିପାଗ ଆଲର୍ଟ"
                "pa" -> "ਮੌਸਮ ਚੇਤਾਵਨੀਆਂ"
                "ur" -> "موسم کی الرٹس"
                else -> "Weather Alerts"
            }
            "My Profile" -> when (code) {
                "hi" -> "मेरी प्रोफाइल"
                "bn" -> "আমার প্রোফাইল"
                "as" -> "মোৰ প্ৰফাইল"
                "gu" -> "મારી પ્રોફાઇલ"
                "kn" -> "ನನ್ನ ಪ್ರೊಫೈಲ್"
                "mr" -> "माझी प्रोफाइल"
                "ml" -> "എന്റെ പ്രൊഫൈൽ"
                "ta" -> "எனது சுயவிவரம்"
                "te" -> "నా ప్రొఫైల్"
                "or" -> "ମୋର ପ୍ରୋଫାଇଲ୍"
                "pa" -> "ਮੇਰੀ ਪ੍ਰੋਫਾਈਲ"
                "ur" -> "میرا پروفائل"
                else -> "My Profile"
            }
            "Home" -> when (code) {
                "hi" -> "होम"
                "bn" -> "হোম"
                "as" -> "হোম"
                "gu" -> "હોમ"
                "kn" -> "ಹೋಮ್"
                "mr" -> "होम"
                "ml" -> "হোম"
                "ta" -> "முகப்பு"
                "te" -> "హోమ్"
                "or" -> "ହୋମ୍"
                "pa" -> "ਹੋਮ"
                "ur" -> "ہوم"
                else -> "Home"
            }
            "Settings" -> when (code) {
                "hi" -> "सेटिंग्स"
                "bn" -> "সেটিংস"
                "as" -> "ছেটিংছ"
                "gu" -> "સેટિંગ્સ"
                "kn" -> "ಸೆಟ್ಟಿಂಗ್‌ಗಳು"
                "mr" -> "सेटिंग्ज"
                "ml" -> "സെറ്റിംഗ്സ്"
                "ta" -> "அமைப்புகள்"
                "te" -> "సెట్టింగ్‌లు"
                "or" -> "ସେଟିଂସ"
                "pa" -> "ਸੈਟਿੰਗਾਂ"
                "ur" -> "سیٹنگز"
                else -> "Settings"
            }
            else -> if (code == "en") text else null
        }
    }
}

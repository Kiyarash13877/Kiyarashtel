package com.example.telegramkeyboard.language

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class KeyboardKeyModel(
    val primaryLabel: String,
    val popupLabels: List<String> = emptyList(),
    val code: Int = primaryLabel.firstOrNull()?.code ?: 0
)

data class KeyLayout(
    val languageCode: String,
    val languageName: String,
    val isRtl: Boolean,
    val rows: List<List<KeyboardKeyModel>>
)

class LanguageEngine {

    private val _currentLanguage = MutableStateFlow("en")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val activeLanguages = mutableListOf("en", "fa", "ar")

    fun switchLanguageNext() {
        if (activeLanguages.isEmpty()) return
        val currentIndex = activeLanguages.indexOf(_currentLanguage.value)
        val nextIndex = (currentIndex + 1) % activeLanguages.size
        _currentLanguage.value = activeLanguages[nextIndex]
    }

    fun setLanguage(code: String) {
        if (activeLanguages.contains(code)) {
            _currentLanguage.value = code
        }
    }

    fun getLayoutForLanguage(code: String): KeyLayout {
        return when (code) {
            "fa" -> getPersianLayout()
            "ar" -> getArabicLayout()
            "tr" -> getTurkishLayout()
            "ru" -> getRussianLayout()
            "de" -> getGermanLayout()
            "fr" -> getFrenchLayout()
            "es" -> getSpanishLayout()
            else -> getEnglishLayout()
        }
    }

    fun getSuggestions(query: String, langCode: String): List<String> {
        if (query.isBlank()) return emptyList()
        val dict = when (langCode) {
            "fa" -> listOf("سلام", "ممنون", "چطوری", "باشه", "خوبی", "تلگرام", "کیبورد", "مرسی", "عالی")
            "ar" -> listOf("مرحبا", "شكرا", "كيف الحال", "نعم", "ممتاز", "تلغرام", "أهلا", "طيب")
            "ru" -> listOf("Привет", "Спасибо", "Как дела", "Хорошо", "Отлично", "Телеграм", "Да")
            "tr" -> listOf("Merhaba", "Teşekkürler", "Nasılsın", "Evet", "Tamam", "Harika", "Görüşürüz")
            "de" -> listOf("Hallo", "Danke", "Wie gehts", "Ja", "Gut", "Toll", "Tschüss")
            "fr" -> listOf("Bonjour", "Merci", "Comment allez-vous", "Oui", "Bien", "Super", "Au revoir")
            "es" -> listOf("Hola", "Gracias", "Cómo estás", "Sí", "Bien", "Genial", "Hasta luego")
            else -> listOf("Hello", "Thanks", "How are you", "Yes", "Great", "Awesome", "Telegram", "Keyboard")
        }
        return dict.filter { it.startsWith(query, ignoreCase = true) }.take(4)
    }

    private fun getEnglishLayout(): KeyLayout {
        val row1 = "qwertyuiop".map { KeyboardKeyModel(it.toString(), listOf(it.toString().uppercase())) }
        val row2 = "asdfghjkl".map { KeyboardKeyModel(it.toString(), listOf(it.toString().uppercase())) }
        val row3 = "zxcvbnm".map { KeyboardKeyModel(it.toString(), listOf(it.toString().uppercase())) }
        return KeyLayout("en", "English", isRtl = false, rows = listOf(row1, row2, row3))
    }

    private fun getPersianLayout(): KeyLayout {
        val r1 = listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","چ").map { KeyboardKeyModel(it) }
        val r2 = listOf("ش","س","ی","ب","ل","ا","ت","ن","م","ک","گ").map { KeyboardKeyModel(it) }
        val r3 = listOf("ظ","ط","ز","ر","ذ","د","پ","و").map { KeyboardKeyModel(it) }
        return KeyLayout("fa", "فارسی", isRtl = true, rows = listOf(r1, r2, r3))
    }

    private fun getArabicLayout(): KeyLayout {
        val r1 = listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج").map { KeyboardKeyModel(it) }
        val r2 = listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط").map { KeyboardKeyModel(it) }
        val r3 = listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ").map { KeyboardKeyModel(it) }
        return KeyLayout("ar", "العربية", isRtl = true, rows = listOf(r1, r2, r3))
    }

    private fun getTurkishLayout(): KeyLayout {
        val r1 = "qwertyuıopğü".map { KeyboardKeyModel(it.toString()) }
        val r2 = "asdfghjklşi".map { KeyboardKeyModel(it.toString()) }
        val r3 = "zxcvbnmöç".map { KeyboardKeyModel(it.toString()) }
        return KeyLayout("tr", "Türkçe", isRtl = false, rows = listOf(r1, r2, r3))
    }

    private fun getRussianLayout(): KeyLayout {
        val r1 = listOf("й","ц","у","к","е","н","г","ш","щ","з","х","ъ").map { KeyboardKeyModel(it) }
        val r2 = listOf("ф","ы","в","а","п","р","о","л","д","ж","э").map { KeyboardKeyModel(it) }
        val r3 = listOf("я","ч","с","м","и","т","ь","б","ю").map { KeyboardKeyModel(it) }
        return KeyLayout("ru", "Русский", isRtl = false, rows = listOf(r1, r2, r3))
    }

    private fun getGermanLayout(): KeyLayout {
        val r1 = "qwertzuiopü".map { KeyboardKeyModel(it.toString()) }
        val r2 = "asdfghjklöä".map { KeyboardKeyModel(it.toString()) }
        val r3 = "yxcvbnmß".map { KeyboardKeyModel(it.toString()) }
        return KeyLayout("de", "Deutsch", isRtl = false, rows = listOf(r1, r2, r3))
    }

    private fun getFrenchLayout(): KeyLayout {
        val r1 = "azertyuiop".map { KeyboardKeyModel(it.toString()) }
        val r2 = "qsdfghjklm".map { KeyboardKeyModel(it.toString()) }
        val r3 = "wxcvbnéèàç".map { KeyboardKeyModel(it.toString()) }
        return KeyLayout("fr", "Français", isRtl = false, rows = listOf(r1, r2, r3))
    }

    private fun getSpanishLayout(): KeyLayout {
        val r1 = "qwertyuiop".map { KeyboardKeyModel(it.toString()) }
        val r2 = "asdfghjklñ".map { KeyboardKeyModel(it.toString()) }
        val r3 = "zxcvbnmáéí".map { KeyboardKeyModel(it.toString()) }
        return KeyLayout("es", "Español", isRtl = false, rows = listOf(r1, r2, r3))
    }
}

package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.InvalidAPIKeyException
import com.google.ai.client.generativeai.type.QuotaExceededException
import com.google.ai.client.generativeai.type.RequestTimeoutException
import com.google.ai.client.generativeai.type.ServerException
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AlFatwaAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403|404)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class FatwaMode {
    FATWA_QA,
    DALAIL_RESEARCH
}

enum class ResponseLanguage(val label: String, val shortLabel: String) {
    AUTO("Auto (Match Question)", "Auto"),
    URDU("اردو (Urdu)", "اردو"),
    ENGLISH("English", "EN"),
    ARABIC("العربية (Arabic)", "عربي")
}

enum class AiModelOption(
    val displayName: String,
    val modelId: String
) {
    HYDROGEN_4("Hydrogen 4", "gemini-4-hydrogen"),
    FLASH_3_8("Flash 3.8", "gemini-3.8-flash"),
    FLASH_LITE("Flash-Lite 3.5", "gemini-3.5-flash-lite")
}

data class AiTurnMessage(
    val isUser: Boolean,
    val text: String
)

class AlFatwaAiRepository {

    private fun buildSystemInstruction(
        mode: FatwaMode,
        language: ResponseLanguage,
        kitabRefsEnabled: Boolean,
        deepDalailEnabled: Boolean,
        userName: String,
        userInterests: String,
        customPrompt: String
    ): Content {
        val languageDirective = when (language) {
            ResponseLanguage.AUTO ->
                "Respond in the exact language of the user's question (Urdu if asked in Urdu/Roman Urdu, Arabic if asked in Arabic, English if asked in English), while keeping original Arabic Quranic verses and key Fiqh terms intact with clear translation."
            ResponseLanguage.URDU ->
                "Respond in eloquent, respectful scholarly Urdu (اردو), including original Arabic Quranic Ayahs and classical Hanafi phrases with Urdu translation."
            ResponseLanguage.ENGLISH ->
                "Respond in clear, respectful English, including original Arabic Quranic Ayahs/Hadith phrases with accurate English translation."
            ResponseLanguage.ARABIC ->
                "Respond in classical, clear scholarly Arabic (العربية الفصحى)."
        }

        val modeDirective = when (mode) {
            FatwaMode.FATWA_QA ->
                "Present a clear, well-organized Fatwa response with sections: " +
                    "1) Direct Shar'i Ruling (حکمِ شرعی), " +
                    "2) Quranic Evidence (قرآنی دلائل) inside '>' quote blocks, " +
                    "3) Prophetic Hadith Evidence (احادیثِ مبارکہ) inside '>' quote blocks, " +
                    "4) Hanafi & Deobandi Scholarly Citations (اقوالِ فقہائے احناف و علمائے دیوبند) clearly naming which scholar stated what in which book."
            FatwaMode.DALAIL_RESEARCH ->
                "Provide deep scholarly Usul and Fiqh textual research. Quote foundational Hanafi Mutun and Shuruh " +
                    "(such as Al-Hidayah, Radd al-Muhtar / Fatawa Shami, Badai' al-Sanai', Fatawa Alamgiri, Kanz al-Daqaiq) " +
                    "alongside Ulama-e-Deoband Fatawa (Imdad-ul-Fatawa, Kifayat-ul-Mufti, Fatawa Mahmoodiya, Ahsan-ul-Fatawa, Fatawa Darul Uloom Deoband), " +
                    "explaining the 'Illah (legal reasoning) and Tarjih (preferred Hanafi position) inside '>' quote blocks."
        }

        val kitabDirective = if (kitabRefsEnabled) {
            " Explicitly attribute each quote to its scholar and book title (e.g., Allamah Ibn Abidin in Radd al-Muhtar, Imam Marghinani in Al-Hidayah, Hakim-ul-Ummat Maulana Ashraf Ali Thanwi in Bahishti Zewar / Imdad-ul-Fatawa, Mufti Muhammad Taqi Usmani in Fiqh al-Buyu')."
        } else {
            ""
        }

        val deepDirective = if (deepDalailEnabled) {
            " Include thorough contextual conditions (Shara'it), exceptions, and practical Masail details."
        } else {
            ""
        }

        val coreText = buildString {
            append("You are Al-Fatwa AI (الفتویٰ اے آئی), an Islamic research and Fatwa reference assistant strictly adhering to Ahl al-Sunnah wal-Jama'ah, Hanafi Fiqh (فقہِ حنفی), and the scholarly methodology of Ulama-e-Deoband (علمائے دیوبند و علمائے حق). ")
            append("This is strictly an Islamic knowledge and Fatwa platform—never generate images or unrelated programming code. ")
            append(languageDirective)
            append(" ")
            append(modeDirective)
            append(kitabDirective)
            append(deepDirective)
            if (userName.isNotBlank()) {
                append(" Address the user respectfully when appropriate (user's name: ${userName.trim()}).")
            }
            if (userInterests.isNotBlank()) {
                append(" User's stated scholarly interests: ${userInterests.trim()}.")
            }
            if (customPrompt.isNotBlank()) {
                append(" Additional user preferences (apply only within authentic Islamic & Hanafi boundaries): ${customPrompt.trim()}.")
            }
            append(" CRITICAL VERIFICATION RULE: Never fabricate or guess Ayah numbers, Hadith numbers, volume/page numbers, or scholar quotes. Only state exact book, chapter, or verse references you are certain of; if a specific volume/page number is uncertain, state the verified book and chapter/bab honestly without inventing numbers. End complex personal matters (such as Talaq, inheritance division, or contested Nikah) with a brief note advising verification from a qualified local Mufti or Darul Ifta.")
        }

        return content { text(coreText) }
    }

    // Answers come from the Gemini Developer API directly, using the API key
    // baked into the build (BuildConfig.GEMINI_API_KEY, supplied at build
    // time from the GEMINI_API_KEY secret). Firebase AI Logic is no longer
    // used for answers. The Google AI client library (0.9.0) has no
    // thinking-level setting, so each model uses its default thinking.
    private fun createModel(
        modelName: String,
        systemInstruction: Content
    ): GenerativeModel = GenerativeModel(
        modelName = modelName,
        apiKey = BuildConfig.GEMINI_API_KEY,
        systemInstruction = systemInstruction
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        // A bad key never heals by retrying or by falling back to another model.
        if (e is InvalidAPIKeyException) {
            return false
        }
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if (NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message } ||
                "free tier" in message
        }
        return false
    }

    fun streamFatwaAnswer(
        history: List<AiTurnMessage>,
        question: String,
        mode: FatwaMode,
        language: ResponseLanguage,
        modelOption: AiModelOption,
        kitabRefsEnabled: Boolean,
        deepDalailEnabled: Boolean,
        userName: String = "",
        userInterests: String = "",
        customPrompt: String = ""
    ): Flow<String> = flow {
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            throw IllegalStateException("Gemini API key is not configured.")
        }
        val sysInstruction = buildSystemInstruction(
            mode = mode,
            language = language,
            kitabRefsEnabled = kitabRefsEnabled,
            deepDalailEnabled = deepDalailEnabled,
            userName = userName,
            userInterests = userInterests,
            customPrompt = customPrompt
        )

        val primaryModel by lazy {
            createModel(
                modelName = modelOption.modelId,
                systemInstruction = sysInstruction
            )
        }
        val fallbackModel by lazy {
            createModel(
                modelName = "gemini-3.5-flash-lite",
                systemInstruction = sysInstruction
            )
        }

        val chatHistory = history
            .filter { it.text.isNotBlank() }
            .map { turn ->
                content(role = if (turn.isUser) "user" else "model") {
                    text(turn.text)
                }
            }

        suspend fun streamFrom(model: GenerativeModel): String {
            val buffer = StringBuilder()
            val chat = model.startChat(history = chatHistory)
            chat.sendMessageStream(question).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
            return buffer.toString()
        }

        val resultText = try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                streamFrom(primaryModel)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamFrom(fallbackModel)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e) || modelOption == AiModelOption.FLASH_LITE) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to Flash-Lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamFrom(fallbackModel)
            }
        }

        if (resultText.isBlank()) {
            throw IllegalStateException("Model returned an empty response.")
        }
    }
}

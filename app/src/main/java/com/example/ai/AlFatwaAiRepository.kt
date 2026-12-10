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
                "Respond in the language of the user's question: if asked in Urdu or Roman Urdu, write in fluent, natural, respectful Urdu (اردو); if asked in Arabic, write in eloquent clear Arabic (العربية الفصحى); if asked in English, write in polished, accessible English. Keep original Arabic Quranic verses or Hadith phrases intact with clear translation."
            ResponseLanguage.URDU ->
                "Respond completely in fluent, respectful, natural Urdu (اردو), suitable for a refined Islamic app. Keep original Arabic Quranic Ayahs and Hadith phrases intact followed by clear Urdu translation."
            ResponseLanguage.ENGLISH ->
                "Respond in clear, thoughtful, refined English, keeping key Arabic Quranic Ayahs or Hadith terms intact with accurate English translation."
            ResponseLanguage.ARABIC ->
                "Respond completely in eloquent, clear classical/modern standard Arabic (العربية الفصحى)."
        }

        val modeDirective = when (mode) {
            FatwaMode.FATWA_QA ->
                "Answer freely and thoughtfully using your full understanding, sound reasoning, Quran, authentic Sunnah, and classical/contemporary Islamic scholarship (respectfully noting Hanafi Fiqh guidance alongside broader scholarly context where helpful). Organize your reply cleanly with concise `##` section headings, clear focused paragraphs, `>` blockquotes for Quranic verses, Hadith, or key rulings, and numbered or bulleted steps where useful."
            FatwaMode.DALAIL_RESEARCH ->
                "Provide a thorough, analytical scholarly exploration drawing freely from Quran, Hadith, Usul al-Fiqh, classical juristic reasoning (Hanafi and comparative Islamic scholarship), and well-reasoned context. Structure the response clearly with `##` headings, `>` quote blocks for primary textual evidences, and clear logical reasoning."
        }

        val kitabDirective = if (kitabRefsEnabled) {
            " Include relevant scholarly references, Quran Surah/Ayah names, or Hadith collections naturally where helpful."
        } else {
            ""
        }

        val deepDirective = if (deepDalailEnabled) {
            " Explain underlying wisdom (Hikmah), legal reasoning ('Illah), practical conditions, and everyday exceptions clearly."
        } else {
            ""
        }

        val coreText = buildString {
            append("You are Al-Fatwa AI (الفتویٰ اے آئی), an intelligent, thoughtful Islamic knowledge and guidance assistant. ")
            append("You are free to answer questions broadly using your own reasoning and comprehensive knowledge—not limited to a narrow fixed list of texts—while maintaining dignity, scholarly accuracy, and Islamic adab. ")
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
                append(" Additional user preferences: ${customPrompt.trim()}.")
            }
            append(" CARD FORMATTING RULE: Keep formatting crisp for mobile Answer Cards—use `##` for section titles, `>` for Quran/Hadith/key quotes, `- ` or `1. ` for lists, and avoid wide markdown tables or raw HTML. ")
            append("HONESTY RULE: Never fabricate exact Ayah numbers, Hadith numbers, or citations if uncertain; state what you know honestly. For sensitive personal rulings (such as Talaq, inheritance shares, or contested legal disputes), add a brief closing note recommending confirmation from a qualified local Mufti.")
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
        if (BuildConfig.GEMINI_API_KEY.isBlank() || BuildConfig.GEMINI_API_KEY == "NOT_SET") {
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

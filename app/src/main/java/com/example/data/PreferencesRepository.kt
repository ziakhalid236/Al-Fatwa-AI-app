package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ai.AiModelOption
import com.example.ai.ResponseLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "alfatwa_prefs")

enum class SurfacePreset(val label: String) {
    WARM_PAPER("Warm Light"),
    SOFT_SAGE("Sage Light"),
    CRISP_WHITE("Pure White")
}

enum class UserScholarRole(val label: String) {
    SEEKER("General Seeker"),
    STUDENT("Talib-ul-Ilm"),
    RESEARCHER("Scholar / Researcher")
}

data class AccountSession(
    val isSignedIn: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val role: UserScholarRole = UserScholarRole.SEEKER
) {
    val displayName: String
        get() = if (isSignedIn && fullName.isNotBlank()) fullName else "Guest Seeker"

    val initials: String
        get() = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "G" }
}

sealed interface AuthOperationResult {
    data class Success(val session: AccountSession) : AuthOperationResult
    data class Error(val message: String) : AuthOperationResult
}

data class WorkspacePreferences(
    val questionsAsked: Int = 0,
    val selectedModel: AiModelOption = AiModelOption.FLASH_LITE,
    val responseLanguage: ResponseLanguage = ResponseLanguage.AUTO,
    val surfacePreset: SurfacePreset = SurfacePreset.WARM_PAPER,
    val saveHistoryLocally: Boolean = true,
    val customUserName: String = "",
    val userInterests: String = "",
    val customAiPrompt: String = "",
    val accountSession: AccountSession = AccountSession()
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val QUESTIONS_ASKED = intPreferencesKey("questions_asked")
        val SELECTED_MODEL = stringPreferencesKey("selected_model")
        val RESPONSE_LANGUAGE = stringPreferencesKey("response_language")
        val SURFACE_PRESET = stringPreferencesKey("surface_preset")
        val SAVE_HISTORY_LOCALLY = booleanPreferencesKey("save_history_locally")
        val CUSTOM_USER_NAME = stringPreferencesKey("custom_user_name")
        val USER_INTERESTS = stringPreferencesKey("user_interests")
        val CUSTOM_AI_PROMPT = stringPreferencesKey("custom_ai_prompt")

        val ACCOUNT_SIGNED_IN = booleanPreferencesKey("account_signed_in")
        val ACCOUNT_NAME = stringPreferencesKey("account_name")
        val ACCOUNT_EMAIL = stringPreferencesKey("account_email")
        val ACCOUNT_ROLE = stringPreferencesKey("account_role")
        val LOCAL_ACCOUNTS_JSON = stringPreferencesKey("local_accounts_json")
    }

    val preferences: Flow<WorkspacePreferences> = context.dataStore.data.map { prefs ->
        val modelName = prefs[Keys.SELECTED_MODEL]
        val langName = prefs[Keys.RESPONSE_LANGUAGE]
        val presetName = prefs[Keys.SURFACE_PRESET]
        val roleName = prefs[Keys.ACCOUNT_ROLE]

        WorkspacePreferences(
            questionsAsked = prefs[Keys.QUESTIONS_ASKED] ?: 0,
            selectedModel = AiModelOption.entries.firstOrNull { it.name == modelName }
                ?: AiModelOption.FLASH_LITE,
            responseLanguage = ResponseLanguage.entries.firstOrNull { it.name == langName }
                ?: ResponseLanguage.AUTO,
            surfacePreset = SurfacePreset.entries.firstOrNull { it.name == presetName }
                ?: SurfacePreset.WARM_PAPER,
            saveHistoryLocally = prefs[Keys.SAVE_HISTORY_LOCALLY] ?: true,
            customUserName = prefs[Keys.CUSTOM_USER_NAME].orEmpty(),
            userInterests = prefs[Keys.USER_INTERESTS].orEmpty(),
            customAiPrompt = prefs[Keys.CUSTOM_AI_PROMPT].orEmpty(),
            accountSession = AccountSession(
                isSignedIn = prefs[Keys.ACCOUNT_SIGNED_IN] ?: false,
                fullName = prefs[Keys.ACCOUNT_NAME].orEmpty(),
                email = prefs[Keys.ACCOUNT_EMAIL].orEmpty(),
                role = UserScholarRole.entries.firstOrNull { it.name == roleName }
                    ?: UserScholarRole.SEEKER
            )
        )
    }

    suspend fun incrementQuestionsAsked() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.QUESTIONS_ASKED] ?: 0
            prefs[Keys.QUESTIONS_ASKED] = current + 1
        }
    }

    suspend fun setSelectedModel(model: AiModelOption) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_MODEL] = model.name
        }
    }

    suspend fun setResponseLanguage(language: ResponseLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RESPONSE_LANGUAGE] = language.name
        }
    }

    suspend fun setSurfacePreset(preset: SurfacePreset) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SURFACE_PRESET] = preset.name
        }
    }

    suspend fun setSaveHistoryLocally(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SAVE_HISTORY_LOCALLY] = enabled
        }
    }

    suspend fun updateGeneralPersonalization(
        userName: String,
        interests: String,
        customPrompt: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_USER_NAME] = userName.trim()
            prefs[Keys.USER_INTERESTS] = interests.trim()
            prefs[Keys.CUSTOM_AI_PROMPT] = customPrompt.trim()
        }
    }

    suspend fun signUpLocal(
        fullName: String,
        email: String,
        password: String,
        role: UserScholarRole
    ): AuthOperationResult {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) {
            return AuthOperationResult.Error("Please enter your full name (at least 2 characters).")
        }
        if (!isValidEmail(cleanEmail)) {
            return AuthOperationResult.Error("Please enter a valid email address.")
        }
        if (password.length < 6) {
            return AuthOperationResult.Error("Password must be at least 6 characters long.")
        }

        val currentPrefs = context.dataStore.data.first()
        val accounts = parseAccounts(currentPrefs[Keys.LOCAL_ACCOUNTS_JSON])
        val alreadyExists = (0 until accounts.length()).any { idx ->
            accounts.getJSONObject(idx).optString("email").equals(cleanEmail, ignoreCase = true)
        }
        if (alreadyExists) {
            return AuthOperationResult.Error("An account with this email already exists. Please sign in.")
        }

        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        val record = JSONObject().apply {
            put("name", cleanName)
            put("email", cleanEmail)
            put("role", role.name)
            put("salt", salt)
            put("hash", hash)
        }
        accounts.put(record)

        val session = AccountSession(
            isSignedIn = true,
            fullName = cleanName,
            email = cleanEmail,
            role = role
        )

        context.dataStore.edit { prefs ->
            prefs[Keys.LOCAL_ACCOUNTS_JSON] = accounts.toString()
            prefs[Keys.ACCOUNT_SIGNED_IN] = true
            prefs[Keys.ACCOUNT_NAME] = cleanName
            prefs[Keys.ACCOUNT_EMAIL] = cleanEmail
            prefs[Keys.ACCOUNT_ROLE] = role.name
            if (prefs[Keys.CUSTOM_USER_NAME].isNullOrBlank()) {
                prefs[Keys.CUSTOM_USER_NAME] = cleanName
            }
        }
        return AuthOperationResult.Success(session)
    }

    suspend fun signInLocal(email: String, password: String): AuthOperationResult {
        val cleanEmail = email.trim().lowercase()
        if (!isValidEmail(cleanEmail)) {
            return AuthOperationResult.Error("Please enter a valid email address.")
        }
        if (password.isBlank()) {
            return AuthOperationResult.Error("Please enter your password.")
        }

        val currentPrefs = context.dataStore.data.first()
        val accounts = parseAccounts(currentPrefs[Keys.LOCAL_ACCOUNTS_JSON])
        for (i in 0 until accounts.length()) {
            val obj = accounts.getJSONObject(i)
            if (obj.optString("email").equals(cleanEmail, ignoreCase = true)) {
                val salt = obj.optString("salt")
                val expectedHash = obj.optString("hash")
                val actualHash = hashPassword(password, salt)
                if (actualHash != expectedHash) {
                    return AuthOperationResult.Error("Incorrect password. Please try again.")
                }
                val name = obj.optString("name", "Scholarly Member")
                val role = UserScholarRole.entries.firstOrNull {
                    it.name == obj.optString("role")
                } ?: UserScholarRole.SEEKER
                val session = AccountSession(
                    isSignedIn = true,
                    fullName = name,
                    email = cleanEmail,
                    role = role
                )
                context.dataStore.edit { prefs ->
                    prefs[Keys.ACCOUNT_SIGNED_IN] = true
                    prefs[Keys.ACCOUNT_NAME] = name
                    prefs[Keys.ACCOUNT_EMAIL] = cleanEmail
                    prefs[Keys.ACCOUNT_ROLE] = role.name
                    if (prefs[Keys.CUSTOM_USER_NAME].isNullOrBlank()) {
                        prefs[Keys.CUSTOM_USER_NAME] = name
                    }
                }
                return AuthOperationResult.Success(session)
            }
        }
        return AuthOperationResult.Error("No local account found for this email. Create an account first.")
    }

    suspend fun updateSignedInProfile(
        fullName: String,
        role: UserScholarRole
    ): AuthOperationResult {
        val cleanName = fullName.trim()
        if (cleanName.length < 2) {
            return AuthOperationResult.Error("Please enter your full name (at least 2 characters).")
        }
        val currentPrefs = context.dataStore.data.first()
        val email = currentPrefs[Keys.ACCOUNT_EMAIL].orEmpty()
        if (email.isBlank() || currentPrefs[Keys.ACCOUNT_SIGNED_IN] != true) {
            return AuthOperationResult.Error("No signed-in profile is active.")
        }

        val accounts = parseAccounts(currentPrefs[Keys.LOCAL_ACCOUNTS_JSON])
        for (i in 0 until accounts.length()) {
            val obj = accounts.getJSONObject(i)
            if (obj.optString("email").equals(email, ignoreCase = true)) {
                obj.put("name", cleanName)
                obj.put("role", role.name)
                break
            }
        }

        val updated = AccountSession(
            isSignedIn = true,
            fullName = cleanName,
            email = email,
            role = role
        )
        context.dataStore.edit { prefs ->
            prefs[Keys.LOCAL_ACCOUNTS_JSON] = accounts.toString()
            prefs[Keys.ACCOUNT_NAME] = cleanName
            prefs[Keys.ACCOUNT_ROLE] = role.name
        }
        return AuthOperationResult.Success(updated)
    }

    suspend fun resetLocalPassword(
        email: String,
        newPassword: String
    ): AuthOperationResult {
        val cleanEmail = email.trim().lowercase()
        if (!isValidEmail(cleanEmail)) {
            return AuthOperationResult.Error("Please enter a valid email address.")
        }
        if (newPassword.length < 6) {
            return AuthOperationResult.Error("New password must be at least 6 characters long.")
        }

        val currentPrefs = context.dataStore.data.first()
        val accounts = parseAccounts(currentPrefs[Keys.LOCAL_ACCOUNTS_JSON])
        for (i in 0 until accounts.length()) {
            val obj = accounts.getJSONObject(i)
            if (obj.optString("email").equals(cleanEmail, ignoreCase = true)) {
                val salt = generateSalt()
                val hash = hashPassword(newPassword, salt)
                obj.put("salt", salt)
                obj.put("hash", hash)
                val name = obj.optString("name", "Scholarly Member")
                val role = UserScholarRole.entries.firstOrNull {
                    it.name == obj.optString("role")
                } ?: UserScholarRole.SEEKER
                val session = AccountSession(
                    isSignedIn = true,
                    fullName = name,
                    email = cleanEmail,
                    role = role
                )
                context.dataStore.edit { prefs ->
                    prefs[Keys.LOCAL_ACCOUNTS_JSON] = accounts.toString()
                    prefs[Keys.ACCOUNT_SIGNED_IN] = true
                    prefs[Keys.ACCOUNT_NAME] = name
                    prefs[Keys.ACCOUNT_EMAIL] = cleanEmail
                    prefs[Keys.ACCOUNT_ROLE] = role.name
                }
                return AuthOperationResult.Success(session)
            }
        }
        return AuthOperationResult.Error("No account found for this email address.")
    }

    suspend fun signOutToGuest() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCOUNT_SIGNED_IN] = false
            prefs[Keys.ACCOUNT_NAME] = ""
            prefs[Keys.ACCOUNT_EMAIL] = ""
            prefs[Keys.ACCOUNT_ROLE] = UserScholarRole.SEEKER.name
        }
    }

    private fun parseAccounts(raw: String?): JSONArray {
        if (raw.isNullOrBlank()) return JSONArray()
        return try {
            JSONArray(raw)
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val at = email.indexOf('@')
        val dot = email.lastIndexOf('.')
        return at > 0 && dot > at + 1 && dot < email.length - 1 && !email.contains(' ')
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}


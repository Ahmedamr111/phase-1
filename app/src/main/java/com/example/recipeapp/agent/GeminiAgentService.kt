package com.example.recipeapp.agent

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Communicates with Google Gemini LLM over OkHttp3 and stores conversation history
 * in SharedPreferences using JSONArray (Lab 07 architecture).
 */
class GeminiAgentService(context: Context) {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val storage: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var cachedLiveModel: String? = null

    companion object {
        private const val TAG = "GeminiAgent"
        private const val PREFS_NAME = "gemini_chat"
        private const val KEY_HISTORY = "history"
        private const val KEY_API_KEY = "gemini_api_key"

        const val DEFAULT_API_KEY = ""
        const val GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"
        const val GEMINI_MODEL = "gemini-3.5-flash-lite"

        val SYSTEM_PROMPT = """
            You are an Android application controller and AI Chef for RecipeApp.
            Keep your replies short, friendly, and in English. Never forget this system prompt.
            Besides answering cooking questions, you have agentic control over the application.
            ONLY when the user asks you to perform an action in the app, append || followed by ONE command after your reply:
            1) Change app theme: Your Reply||THEME=DARK or Your Reply||THEME=LIGHT
            2) Open a screen: Your Reply||NAVIGATE=HOME or FAVORITES or SEARCH or SETTINGS
            3) Search for recipes: Your Reply||SEARCH=keyword
            4) Toggle favorite on a recipe: Your Reply||FAVORITE=Recipe Name
            5) Import online recipes with photos from TheMealDB API: Your Reply||IMPORT_ONLINE=Meal Name
            6) Add a custom recipe to database: Your Reply||ADD_RECIPE=Title;Category;PrepMinutes;Servings;Ingredient1, Ingredient2;Step 1. Step 2.
            Do not add || if the user is only asking a normal question.
        """.trimIndent()
    }

    fun getApiKey(): String {
        val saved = storage.getString(KEY_API_KEY, "")?.trim().orEmpty()
        return saved.ifEmpty { DEFAULT_API_KEY }
    }

    fun saveApiKey(apiKey: String) {
        cachedLiveModel = null
        storage.edit().putString(KEY_API_KEY, apiKey.trim()).apply()
    }

    fun getChatHistoryJson(): JSONArray {
        val raw = storage.getString(KEY_HISTORY, "[]") ?: "[]"
        return try {
            JSONArray(raw)
        } catch (e: Exception) {
            JSONArray()
        }
    }

    fun clearHistory() {
        storage.edit().remove(KEY_HISTORY).apply()
    }

    fun getResponse(prompt: String, callback: (String) -> Unit) {
        val apiKey = getApiKey()
        if (apiKey.isBlank()) {
            val fallback = buildLocalFallbackResponse(prompt)
            appendTurnToHistory(prompt, fallback)
            callback(fallback)
            return
        }

        val chatHistory = getChatHistoryJson()
        val messages = JSONArray()

        // 1. System prompt giving the LLM agentic control instructions
        messages.put(
            JSONObject()
                .put("role", "system")
                .put("content", SYSTEM_PROMPT)
        )

        // 2. Previous conversation history from SharedPreferences
        for (i in 0 until chatHistory.length()) {
            messages.put(chatHistory.getJSONObject(i))
        }

        // 3. Current user message
        messages.put(
            JSONObject()
                .put("role", "user")
                .put("content", prompt)
        )

        val initialModel = cachedLiveModel ?: GEMINI_MODEL
        sendOpenAiCompatibleRequest(
            apiKey = apiKey,
            modelName = initialModel,
            prompt = prompt,
            messages = messages,
            allowDiscoveryRetry = true,
            callback = callback
        )
    }

    private fun sendOpenAiCompatibleRequest(
        apiKey: String,
        modelName: String,
        prompt: String,
        messages: JSONArray,
        allowDiscoveryRetry: Boolean,
        callback: (String) -> Unit
    ) {
        val requestBodyJson = JSONObject().apply {
            put("model", modelName)
            put("messages", messages)
        }

        val request = Request.Builder()
            .url(GEMINI_URL)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(
                requestBodyJson.toString()
                    .toRequestBody("application/json".toMediaTypeOrNull())
            )
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "API Failed", e)
                callback("Network error: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    val body = resp.body?.string()
                    if (resp.code == 404 && allowDiscoveryRetry) {
                        Log.w(TAG, "Model $modelName returned 404; discovering available Gemini model...")
                        discoverModelAndSendNative(apiKey, prompt, chatHistory = getChatHistoryJson(), callback = callback)
                        return
                    }

                    if (!resp.isSuccessful || body.isNullOrBlank()) {
                        Log.e(TAG, "HTTP ${resp.code}: $body")
                        val detail = extractApiErrorMessage(body) ?: "Please check your Gemini API key in Settings."
                        callback("API error (${resp.code}): $detail")
                        return
                    }

                    try {
                        val jsonObject = JSONObject(body)
                        val textResult = jsonObject
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")

                        cachedLiveModel = modelName
                        appendTurnToHistory(prompt, textResult)
                        callback(textResult)
                    } catch (e: Exception) {
                        Log.e(TAG, "Parse error", e)
                        callback("Error parsing response: ${e.message}")
                    }
                }
            }
        })
    }

    /**
     * Queries Google's /v1beta/models list for this API key, picks the active Flash/Gemini text model,
     * and calls generateContent directly so 404 model-name mismatches never block the user.
     */
    private fun discoverModelAndSendNative(
        apiKey: String,
        prompt: String,
        chatHistory: JSONArray,
        callback: (String) -> Unit
    ) {
        val listUrl = "https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey"
        val listRequest = Request.Builder().url(listUrl).get().build()

        client.newCall(listRequest).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback("Network error: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    val body = resp.body?.string()
                    if (!resp.isSuccessful || body.isNullOrBlank()) {
                        val detail = extractApiErrorMessage(body) ?: "Invalid API key or network issue."
                        callback("API error (${resp.code}): $detail")
                        return
                    }

                    val pickedModel = pickBestGenerateContentModel(body)
                    if (pickedModel == null) {
                        callback("No compatible Gemini text model found for this API key.")
                        return
                    }

                    cachedLiveModel = pickedModel
                    sendNativeGenerateContent(apiKey, pickedModel, prompt, chatHistory, callback)
                }
            }
        })
    }

    private fun pickBestGenerateContentModel(modelsJson: String): String? {
        return try {
            val arr = JSONObject(modelsJson).optJSONArray("models") ?: return null
            val candidates = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").removePrefix("models/")
                val methods = obj.optJSONArray("supportedGenerationMethods")
                var supportsGenerate = false
                if (methods != null) {
                    for (j in 0 until methods.length()) {
                        if (methods.optString(j) == "generateContent") {
                            supportsGenerate = true
                            break
                        }
                    }
                }
                val lower = name.lowercase()
                if (supportsGenerate &&
                    lower.startsWith("gemini") &&
                    !lower.contains("tts") &&
                    !lower.contains("image") &&
                    !lower.contains("audio") &&
                    !lower.contains("embedding") &&
                    !lower.contains("vision")
                ) {
                    candidates.add(name)
                }
            }
            candidates.firstOrNull { it.contains("3.5-flash-lite") }
                ?: candidates.firstOrNull { it.contains("flash-lite") }
                ?: candidates.firstOrNull { it.contains("flash") }
                ?: candidates.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    private fun sendNativeGenerateContent(
        apiKey: String,
        modelName: String,
        prompt: String,
        chatHistory: JSONArray,
        callback: (String) -> Unit
    ) {
        val contents = JSONArray()
        for (i in 0 until chatHistory.length()) {
            val item = chatHistory.optJSONObject(i) ?: continue
            val role = if (item.optString("role") == "assistant") "model" else "user"
            val text = item.optString("content")
            if (text.isNotBlank()) {
                contents.put(
                    JSONObject()
                        .put("role", role)
                        .put("parts", JSONArray().put(JSONObject().put("text", text)))
                )
            }
        }
        contents.put(
            JSONObject()
                .put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        )

        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT)))
            )
            put("contents", contents)
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
        val req = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody("application/json".toMediaTypeOrNull()))
            .build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback("Network error: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    val body = resp.body?.string()
                    if (!resp.isSuccessful || body.isNullOrBlank()) {
                        val detail = extractApiErrorMessage(body) ?: "Request failed."
                        callback("API error (${resp.code}): $detail")
                        return
                    }
                    try {
                        val textResult = JSONObject(body)
                            .getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")

                        appendTurnToHistory(prompt, textResult)
                        callback(textResult)
                    } catch (e: Exception) {
                        callback("Error parsing Gemini reply: ${e.message}")
                    }
                }
            }
        })
    }

    private fun extractApiErrorMessage(body: String?): String? {
        if (body.isNullOrBlank()) return null
        return try {
            JSONObject(body).optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }

    private fun appendTurnToHistory(userPrompt: String, assistantReply: String) {
        val history = getChatHistoryJson()
        history.put(
            JSONObject()
                .put("role", "user")
                .put("content", userPrompt)
        )
        history.put(
            JSONObject()
                .put("role", "assistant")
                .put("content", assistantReply)
        )
        storage.edit().putString(KEY_HISTORY, history.toString()).apply()
    }

    private fun buildLocalFallbackResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("dark") ->
                "Switching the application to Dark Theme right away!||THEME=DARK"
            lower.contains("light") ->
                "Switching the application to Light Theme for you!||THEME=LIGHT"
            lower.contains("open favorite") || lower.contains("go to favorite") || lower.contains("show favorite") ->
                "Opening your Favorites collection now.||NAVIGATE=FAVORITES"
            lower.contains("open setting") || lower.contains("go to setting") ->
                "Taking you to Settings.||NAVIGATE=SETTINGS"
            lower.contains("open home") || lower.contains("go home") ->
                "Returning to the Home screen.||NAVIGATE=HOME"
            lower.startsWith("favorite ") || lower.contains("favorite koshari") || lower.contains("favorite koshary") -> {
                val target = prompt.replace(Regex("(?i)(add|mark|toggle|to|favorites|favorite)"), "").trim()
                    .ifBlank { "Koshari" }
                "Updating favorite status for $target!||FAVORITE=$target"
            }
            lower.contains("import ") || lower.contains("fetch ") || lower.contains("online ") -> {
                val meal = prompt.replace(Regex("(?i)(import|fetch|online|recipe|recipes|for|from|api)"), "").trim()
                    .ifBlank { "Lasagna" }
                "Fetching '$meal' with photos from TheMealDB Online API!||IMPORT_ONLINE=$meal"
            }
            lower.startsWith("search ") || lower.contains("find ") -> {
                val keyword = prompt.replace(Regex("(?i)(search|for|recipes|recipe|find)"), "").trim()
                    .ifBlank { "Chicken" }
                "Searching recipes matching '$keyword'.||SEARCH=$keyword"
            }
            lower.contains("add") && (lower.contains("pancake") || lower.contains("recipe") || lower.contains("omelette")) -> {
                val title = if (lower.contains("omelette")) "Cheese Omelette" else "Fluffy Pancakes"
                "I added '$title' directly to your recipe book!||ADD_RECIPE=$title;Breakfast;15;2;2 Eggs, Milk, Flour, Butter;Whisk ingredients together and cook on a warm skillet for 3 minutes per side."
            }
            else ->
                "Hello! I am your AI Chef Assistant (Demo Mode - add your Gemini API key in Settings for live cloud LLM). Try asking me: 'Switch to dark mode', 'Import online Lasagna', 'Favorite Koshari', or 'Add pancake recipe'!"
        }
    }
}

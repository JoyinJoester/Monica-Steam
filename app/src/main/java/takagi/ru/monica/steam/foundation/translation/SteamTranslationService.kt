package takagi.ru.monica.steam.foundation.translation

import android.content.Context
import okhttp3.HttpUrl.Companion.toHttpUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class SteamTranslationProvider(val storedValue: String) {
    GOOGLE("google"),
    MYMEMORY("mymemory"),
    LINGVA("lingva"),
    DISABLED("disabled");

    companion object {
        fun fromStored(value: String?): SteamTranslationProvider =
            if (value == "microsoft") LINGVA else entries.firstOrNull { it.storedValue == value } ?: GOOGLE
    }
}

class SteamTranslationPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val providerFlow: Flow<SteamTranslationProvider> = sharedProviderFlow.also {
        it.value = currentProvider()
    }

    fun currentProvider(): SteamTranslationProvider =
        SteamTranslationProvider.fromStored(prefs.getString(KEY_PROVIDER, null))

    fun setProvider(provider: SteamTranslationProvider) {
        prefs.edit().putString(KEY_PROVIDER, provider.storedValue).apply()
        sharedProviderFlow.value = provider
    }

    companion object {
        private const val PREFS_NAME = "monica_steam_translation_prefs"
        private const val KEY_PROVIDER = "provider"
        private val sharedProviderFlow = MutableStateFlow(SteamTranslationProvider.GOOGLE)
        val stateFlow = sharedProviderFlow.asStateFlow()
    }
}

object SteamTranslationService {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()
    private val engine = SteamTranslationEngine(::requestTranslation)

    fun targetLanguageCode(locale: Locale = Locale.getDefault()): String {
        val lang = locale.language.lowercase(Locale.US)
        if (lang == "zh") {
            val country = locale.country.uppercase(Locale.US)
            return if (locale.script == "Hant" || country in setOf("TW", "HK", "MO")) "zh-TW" else "zh-CN"
        }
        return lang.ifBlank { "en" }
    }

    suspend fun translate(
        context: Context,
        text: String,
        targetLanguage: String = targetLanguageCode(context.resources.configuration.locales[0]),
        providerOverride: SteamTranslationProvider? = null
    ): Result<String> {
        val provider = providerOverride ?: SteamTranslationPreferences(context).currentProvider()
        return withContext(Dispatchers.IO) { engine.translate(text, targetLanguage, provider) }
    }

    suspend fun translateBatch(
        context: Context,
        items: List<String>,
        targetLanguage: String = targetLanguageCode(context.resources.configuration.locales[0])
    ): Result<Map<String, String>> {
        val provider = SteamTranslationPreferences(context).currentProvider()
        return withContext(Dispatchers.IO) { engine.translateBatch(items, targetLanguage, provider) }
    }

    private fun requestTranslation(provider: SteamTranslationProvider, text: String, target: String): String = when (provider) {
        SteamTranslationProvider.GOOGLE -> translateWithGoogle(text, target)
        SteamTranslationProvider.MYMEMORY -> translateWithMyMemory(text, target)
        SteamTranslationProvider.LINGVA -> translateWithLingva(text, target)
        SteamTranslationProvider.DISABLED -> error("Translation disabled")
    }

    private fun translateWithGoogle(text: String, target: String): String {
        val url = "https://translate.googleapis.com/translate_a/single".toHttpUrl().newBuilder()
            .addQueryParameter("client", "gtx").addQueryParameter("sl", "auto")
            .addQueryParameter("tl", target).addQueryParameter("dt", "t")
            .addQueryParameter("q", text).build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Google translate HTTP ${response.code}")
            val source = response.body?.source() ?: error("Missing translation response")
            source.request(1_048_577)
            check(source.buffer.size <= 1_048_576) { "Translation response too large" }
            val body = source.readUtf8()
            val root = json.parseToJsonElement(body) as? JsonArray ?: error("Invalid Google payload")
            val sentences = root.firstOrNull() as? JsonArray ?: error("Missing sentences")
            val sb = StringBuilder()
            sentences.forEach { element ->
                val part = (element as? JsonArray)?.firstOrNull() as? JsonPrimitive
                part?.contentOrNull?.let(sb::append)
            }
            return sb.toString().ifBlank { error("Empty Google result") }
        }
    }

    private fun translateWithMyMemory(text: String, target: String): String {
        val url = "https://api.mymemory.translated.net/get".toHttpUrl().newBuilder()
            .addQueryParameter("q", text).addQueryParameter("langpair", "en|$target").build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Monica-Steam")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("MyMemory HTTP ${response.code}")
            val source = response.body?.source() ?: error("Missing translation response")
            source.request(1_048_577)
            check(source.buffer.size <= 1_048_576) { "Translation response too large" }
            val body = source.readUtf8()
            val root = json.parseToJsonElement(body) as? JsonObject ?: error("Invalid MyMemory payload")
            check((root["responseStatus"] as? JsonPrimitive)?.content == "200" &&
                (root["quotaFinished"] as? JsonPrimitive)?.content != "true") { "Translation unavailable or quota exceeded" }
            val data = root["responseData"] as? JsonObject ?: error("Missing responseData")
            return (data["translatedText"] as? JsonPrimitive)?.contentOrNull
                ?.takeIf(String::isNotBlank)
                ?: error("Empty MyMemory result")
        }
    }

    private fun translateWithLingva(text: String, target: String): String {
        val code = if (target.equals("zh-CN", ignoreCase = true)) "zh" else target
        val url = "https://lingva.ml/api/v1/".toHttpUrl().newBuilder()
            .addPathSegment("auto").addPathSegment(code).addPathSegment(text).build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Monica-Steam")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Lingva HTTP ${response.code}")
            val source = response.body?.source() ?: error("Missing translation response")
            source.request(1_048_577)
            check(source.buffer.size <= 1_048_576) { "Translation response too large" }
            val body = source.readUtf8()
            val root = json.parseToJsonElement(body) as? JsonObject ?: error("Invalid Lingva payload")
            return (root["translation"] as? JsonPrimitive)?.contentOrNull
                ?.takeIf(String::isNotBlank)
                ?: error("Empty Lingva result")
        }
    }
}

package takagi.ru.monica.steam.foundation.translation

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Translate only through the selected provider; preserve text and category identities. */
internal class SteamTranslationEngine(
    private val request: (SteamTranslationProvider, String, String) -> String
) {
    private data class Key(val provider: SteamTranslationProvider, val target: String, val source: String)
    private val cache = LinkedHashMap<Key, String>(16, 0.75f, true)

    suspend fun translate(text: String, target: String, provider: SteamTranslationProvider): Result<String> {
        if (provider == SteamTranslationProvider.DISABLED) return Result.failure(IllegalStateException("Translation disabled"))
        if (text.isBlank()) return Result.success(text)
        return try {
            require(text.length <= 100_000) { "Text is too long to translate in one request" }
            require(target.matches(Regex("[A-Za-z]{2,3}(-[A-Za-z]{2,4})?"))) { "Invalid target language" }
            currentCoroutineContext().ensureActive()
            val key = Key(provider, target, text)
            synchronized(cache) { cache[key] }?.let { return Result.success(it) }
            val maxBytes = if (provider == SteamTranslationProvider.MYMEMORY) 450 else 3000
            val translated = buildString {
                translationChunks(text, maxBytes).forEach { chunk ->
                    currentCoroutineContext().ensureActive()
                    if (chunk.isBlank()) append(chunk) else {
                        val value = request(provider, chunk.trim(), target)
                        currentCoroutineContext().ensureActive()
                        check(value.isNotBlank()) { "Empty translation response" }
                        append(chunk.takeWhile(Char::isWhitespace)).append(value.trim())
                            .append(chunk.takeLastWhile(Char::isWhitespace))
                    }
                }
            }
            synchronized(cache) {
                cache[key] = translated
                while (cache.size > 128 || cache.entries.sumOf { it.key.source.length + it.value.length } > 256_000) {
                    cache.remove(cache.keys.first())
                }
            }
            Result.success(translated)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun translateBatch(items: List<String>, target: String, provider: SteamTranslationProvider): Result<Map<String, String>> {
        val result = linkedMapOf<String, String>()
        for (original in items.map(String::trim).filter(String::isNotBlank).distinct()) {
            val translated = translate(original, target, provider)
            if (translated.isFailure) return Result.failure(translated.exceptionOrNull()!!)
            result[original] = translated.getOrThrow()
        }
        return Result.success(result)
    }
}

/** Preserve every code point within UTF-8 service limits; prefer whitespace boundaries. */
internal fun translationChunks(text: String, maxBytes: Int): List<String> {
    require(maxBytes >= 4)
    val chunks = mutableListOf<String>()
    var start = 0
    while (start < text.length) {
        var end = start
        var bytes = 0
        var boundary = -1
        while (end < text.length) {
            val codePoint = text.codePointAt(end)
            val count = String(Character.toChars(codePoint)).toByteArray(Charsets.UTF_8).size
            if (bytes + count > maxBytes) break
            bytes += count
            end += Character.charCount(codePoint)
            if (Character.isWhitespace(codePoint)) boundary = end
        }
        if (end < text.length && boundary > start) end = boundary
        chunks += text.substring(start, end)
        start = end
    }
    return chunks
}

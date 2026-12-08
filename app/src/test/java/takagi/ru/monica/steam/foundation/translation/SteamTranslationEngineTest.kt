package takagi.ru.monica.steam.foundation.translation

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class SteamTranslationEngineTest {
    @Test fun longMultilingualTextKeepsEveryCodePoint() = runTest {
        val text = "Hello 世界 \uD83D\uDE00\n".repeat(1000)
        for (limit in listOf(4, 450, 3000)) {
            val chunks = translationChunks(text, limit)
            assertEquals(text, chunks.joinToString(""))
            assertTrue(chunks.all { it.toByteArray(Charsets.UTF_8).size <= limit })
            assertTrue(chunks.all { !Character.isLowSurrogate(it.first()) && !Character.isHighSurrogate(it.last()) })
        }
        val engine = SteamTranslationEngine { _, value, _ -> value }
        assertEquals(text, engine.translate(text, "zh-CN", SteamTranslationProvider.GOOGLE).getOrThrow())
    }

    @Test fun batchLabelsCannotShiftWhenProviderChangesNewlines() = runTest {
        val engine = SteamTranslationEngine { _, value, _ -> "Translated $value\nextra" }
        val result = engine.translateBatch(listOf("Rarity", "Type", "Rarity"), "en", SteamTranslationProvider.LINGVA).getOrThrow()
        assertEquals(mapOf("Rarity" to "Translated Rarity\nextra", "Type" to "Translated Type\nextra"), result)
    }

    @Test fun selectedProviderFailureDoesNotSendTextElsewhereOrReturnPartialText() = runTest {
        val providers = mutableListOf<SteamTranslationProvider>()
        val engine = SteamTranslationEngine { provider, _, _ ->
            providers += provider
            if (providers.size == 2) error("Quota exceeded")
            "translated"
        }
        val result = engine.translate("long text ".repeat(100), "zh-TW", SteamTranslationProvider.MYMEMORY)
        assertTrue(result.isFailure)
        assertEquals(listOf(SteamTranslationProvider.MYMEMORY, SteamTranslationProvider.MYMEMORY), providers)
    }

    @Test fun disabledNeverUsesNetworkAndCacheIncludesProviderAndTarget() = runTest {
        var calls = 0
        val engine = SteamTranslationEngine { provider, text, target -> calls++; "$provider $target $text" }
        assertTrue(engine.translate("Hello", "ja", SteamTranslationProvider.DISABLED).isFailure)
        assertEquals(0, calls)
        repeat(2) { engine.translate("Hello", "ja", SteamTranslationProvider.GOOGLE).getOrThrow() }
        engine.translate("Hello", "ru", SteamTranslationProvider.GOOGLE).getOrThrow()
        engine.translate("Hello", "ru", SteamTranslationProvider.LINGVA).getOrThrow()
        assertEquals(3, calls)
    }

    @Test fun cancellationIsNotReportedAsTranslationFailure() = runTest {
        val engine = SteamTranslationEngine { _, _, _ -> throw CancellationException("screen closed") }
        try {
            engine.translate("Hello", "en", SteamTranslationProvider.GOOGLE)
            fail("Cancellation must propagate")
        } catch (_: CancellationException) { }
    }

    @Test fun invalidInputDoesNotMakeNetworkRequest() = runTest {
        val engine = SteamTranslationEngine { _, _, _ -> error("Must not send") }
        assertTrue(engine.translate("x".repeat(100_001), "en", SteamTranslationProvider.GOOGLE).isFailure)
        assertTrue(engine.translate("Hello", "../en", SteamTranslationProvider.GOOGLE).isFailure)
        assertEquals(SteamTranslationProvider.LINGVA, SteamTranslationProvider.fromStored("microsoft"))
    }
}

package takagi.ru.monica.steam.library

import java.io.IOException
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SteamCurrencyExchangeServiceTest {
    private fun client(hosts: MutableList<String>, failing: Set<String>) = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
            hosts += request.url.host
            if (request.url.host in failing) throw IOException("unreachable")
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body("""{"result":"success","base_code":"CNY","time_last_update_unix":123,"rates":{"CNY":1,"USD":0.15}}""".toResponseBody())
                .build()
        }
        .build()

    @Test
    fun defaultEndpointAnswersWithoutAskingTheFallback() {
        val hosts = mutableListOf<String>()
        val rates = SteamCurrencyExchangeService(client = client(hosts, emptySet())).fetchCnyRates()
        assertEquals(0.15, rates.unitsPerCny.getValue("USD"), 0.000001)
        assertEquals(listOf("open.er-api.com"), hosts)
    }

    @Test
    fun fallbackEndpointIsUsedWhenTheDefaultFails() {
        val hosts = mutableListOf<String>()
        val rates = SteamCurrencyExchangeService(client = client(hosts, setOf("open.er-api.com"))).fetchCnyRates()
        assertEquals(0.15, rates.unitsPerCny.getValue("USD"), 0.000001)
        assertEquals(listOf("open.er-api.com", "allratestoday.com"), hosts)
    }

    @Test
    fun theDefaultEndpointErrorIsReportedWhenBothFail() {
        val hosts = mutableListOf<String>()
        val service = SteamCurrencyExchangeService(client = client(hosts, setOf("open.er-api.com", "allratestoday.com")))
        assertThrows(IOException::class.java) { service.fetchCnyRates() }
        assertEquals(listOf("open.er-api.com", "allratestoday.com"), hosts)
    }

    @Test
    fun disabledFallbackDoesNotSendASecondRequest() {
        val hosts = mutableListOf<String>()
        val service = SteamCurrencyExchangeService(
            client = client(hosts, setOf("open.er-api.com")), fallbackEndpoint = null)
        assertThrows(IOException::class.java) { service.fetchCnyRates() }
        assertEquals(listOf("open.er-api.com"), hosts)
    }

    @Test
    fun rejectedOrMalformedPrimaryUsesValidPartialFallbackRates() {
        for (primaryCode in listOf(429, 200)) {
            val hosts = mutableListOf<String>()
            val http = OkHttpClient.Builder().addInterceptor { chain ->
                val primary = chain.request().url.host == "open.er-api.com"
                hosts += chain.request().url.host
                Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                    .code(if (primary) primaryCode else 200).message("Offline fixture")
                    .body((if (primary) "invalid JSON" else
                        """{"result":"success","base_code":"CNY","rates":{"CNY":1,"EUR":0.13}}""").toResponseBody())
                    .build()
            }.build()
            val rates = SteamCurrencyExchangeService(client = http).fetchCnyRates()
            assertEquals(setOf("CNY", "EUR"), rates.unitsPerCny.keys)
            assertEquals(listOf("open.er-api.com", "allratestoday.com"), hosts)
        }
    }

    @Test
    fun invalidFallbackHostIsNeverContactedAndOriginalFailureIsPreserved() {
        val hosts = mutableListOf<String>()
        val primaryFailure = IOException("primary unavailable")
        val http = OkHttpClient.Builder().addInterceptor { chain ->
            hosts += chain.request().url.host
            throw primaryFailure
        }.build()
        val service = SteamCurrencyExchangeService(client = http,
            fallbackEndpoint = "https://untrusted.invalid/latest/CNY")
        org.junit.Assert.assertSame(primaryFailure, assertThrows(IOException::class.java) { service.fetchCnyRates() })
        assertEquals(listOf("open.er-api.com"), hosts)
    }

    @Test
    fun cancellationDoesNotStartFallbackOrHideFallbackCancellation() {
        for (cancelPrimary in listOf(true, false)) {
            val hosts = mutableListOf<String>()
            val cancellation = kotlinx.coroutines.CancellationException("cancelled")
            val http = OkHttpClient.Builder().addInterceptor { chain ->
                hosts += chain.request().url.host
                if (cancelPrimary || chain.request().url.host == "allratestoday.com") throw cancellation
                throw IOException("primary unavailable")
            }.build()
            val service = SteamCurrencyExchangeService(client = http)
            org.junit.Assert.assertSame(cancellation,
                assertThrows(kotlinx.coroutines.CancellationException::class.java) { service.fetchCnyRates() })
            assertEquals(if (cancelPrimary) listOf("open.er-api.com") else
                listOf("open.er-api.com", "allratestoday.com"), hosts)
        }
    }
}

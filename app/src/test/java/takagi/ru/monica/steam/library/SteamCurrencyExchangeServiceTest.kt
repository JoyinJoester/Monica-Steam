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
}

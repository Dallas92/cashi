package com.cashi.feew.restate

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@SpringBootTest(properties = ["restate.sdk.http.port=19080"])
@ActiveProfiles("test")
class RestateEndpointTest {
    @Test
    fun `given the application is running when restate asks for the endpoint manifest then the ping service and the fee workflow are listed`() {
        val request =
            HttpRequest
                .newBuilder(URI.create("http://localhost:19080/discover"))
                .header("Accept", "application/vnd.restate.endpointmanifest.v3+json")
                .build()

        val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())

        assertEquals(200, response.statusCode())
        assertTrue(response.body().contains("PingService"), response.body())
        assertTrue(response.body().contains("ping"), response.body())
        assertTrue(response.body().contains("FeeWorkflow"), response.body())
    }
}

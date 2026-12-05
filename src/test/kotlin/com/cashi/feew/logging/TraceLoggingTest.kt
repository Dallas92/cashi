package com.cashi.feew.logging

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.micrometer.tracing.test.autoconfigure.AutoConfigureTracing
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import kotlin.test.assertTrue

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTracing
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension::class)
class TraceLoggingTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `given a fee request when posted then the log lines carry a trace id and a span id`(output: CapturedOutput) {
        mockMvc.perform(
            post("/transaction/fee")
                .with(httpBasic("fee-client", "fee-secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """{"transaction_id": "txn_001", "amount": 1000, "asset": "USD",
                       "asset_type": "FIAT", "type": "Mobile Top Up"}""",
                ),
        )

        val line = output.out.lines().first { it.contains("Calculating fee for transaction txn_001") }
        assertTrue(Regex("\\[[0-9a-f]{16,32},[0-9a-f]{16}] ").containsMatchIn(line), line)
    }
}

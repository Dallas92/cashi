package com.cashi.feew.logging

import org.hamcrest.Matchers.matchesPattern
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.micrometer.tracing.test.autoconfigure.AutoConfigureTracing
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTracing
@ActiveProfiles("test")
class TraceIdHeaderTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `given any request when it is answered then the trace id is returned in the x-trace-id header`() {
        mockMvc
            .perform(get("/actuator/health"))
            .andExpect(status().isOk)
            .andExpect(header().string("X-Trace-Id", matchesPattern("[0-9a-f]{16,32}")))
    }

    @Test
    fun `given a request without credentials when it is rejected then the 401 also carries the trace id`() {
        mockMvc
            .perform(post("/transaction/fee").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized)
            .andExpect(header().string("X-Trace-Id", matchesPattern("[0-9a-f]{16,32}")))
    }
}

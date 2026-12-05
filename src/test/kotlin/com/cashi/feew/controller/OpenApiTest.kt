package com.cashi.feew.controller

import com.cashi.feew.config.ClockConfig
import com.cashi.feew.config.OpenApiConfig
import com.cashi.feew.fee.MobileTopUpFeeRule
import com.cashi.feew.service.FeeCalculatorService
import org.junit.jupiter.api.Test
import org.springdoc.core.configuration.SpringDocConfiguration
import org.springdoc.core.configuration.SpringDocKotlinConfiguration
import org.springdoc.core.properties.SpringDocConfigProperties
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(FeeController::class)
@ImportAutoConfiguration(
    SpringDocConfiguration::class,
    SpringDocConfigProperties::class,
    SpringDocWebMvcConfiguration::class,
    SpringDocKotlinConfiguration::class,
)
@Import(OpenApiConfig::class, ClockConfig::class, FeeCalculatorService::class, MobileTopUpFeeRule::class)
class OpenApiTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `given the app when api docs are requested then the title and the fee endpoint are documented`() {
        mockMvc
            .perform(get("/v3/api-docs"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.info.title").value("Fee Workflow Service"))
            .andExpect(jsonPath("$.paths['/transaction/fee'].post.summary").exists())
    }

    @Test
    fun `given the app when api docs are requested then request and error responses are documented`() {
        mockMvc
            .perform(get("/v3/api-docs"))
            .andExpect(jsonPath("$.paths['/transaction/fee'].post.responses['200']").exists())
            .andExpect(jsonPath("$.paths['/transaction/fee'].post.responses['400']").exists())
            .andExpect(jsonPath("$.paths['/transaction/fee'].post.responses['422']").exists())
    }

    @Test
    fun `given the app when api docs are requested then fields use snake case`() {
        mockMvc
            .perform(get("/v3/api-docs"))
            .andExpect(jsonPath("$.components.schemas.FeeRequest.properties.transaction_id.example").value("txn_001"))
            .andExpect(jsonPath("$.components.schemas.FeeResponse.properties.created_at").exists())
    }
}

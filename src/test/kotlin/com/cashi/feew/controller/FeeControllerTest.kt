package com.cashi.feew.controller

import com.cashi.feew.fee.MobileTopUpFeeRule
import com.cashi.feew.service.FeeCalculatorService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@WebMvcTest(FeeController::class)
@Import(FeeCalculatorService::class, MobileTopUpFeeRule::class, FeeControllerTest.FixedClockConfig::class)
class FeeControllerTest {
    @TestConfiguration
    class FixedClockConfig {
        @Bean
        fun clock(): Clock = Clock.fixed(Instant.parse("2023-08-30T15:42:17.610059Z"), ZoneOffset.UTC)
    }

    @Autowired
    private lateinit var mockMvc: MockMvc

    private fun postFee(body: String) =
        mockMvc.perform(post("/transaction/fee").contentType(MediaType.APPLICATION_JSON).content(body))

    private fun request(
        transactionId: String = "\"txn_001\"",
        amount: String = "1000",
        asset: String = "\"USD\"",
        assetType: String = "\"FIAT\"",
        type: String = "\"Mobile Top Up\"",
    ) = """
        {"transaction_id": $transactionId, "amount": $amount, "asset": $asset,
         "asset_type": $assetType, "type": $type}
        """.trimIndent()

    @Test
    fun `given the challenge sample request when posted then the sample response is returned`() {
        postFee(request())
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.transaction_id").value("txn_001"))
            .andExpect(jsonPath("$.amount").value(1000.00))
            .andExpect(jsonPath("$.asset").value("USD"))
            .andExpect(jsonPath("$.asset_type").value("FIAT"))
            .andExpect(jsonPath("$.type").value("Mobile Top Up"))
            .andExpect(jsonPath("$.fee").value(1.5))
            .andExpect(jsonPath("$.state").value("SETTLED - PENDING FEE"))
            .andExpect(jsonPath("$.rate").value(0.0015))
            .andExpect(jsonPath("$.created_at").value("2023-08-30 15:42:17.610059"))
            .andExpect(jsonPath("$.description").value("Standard fee rate of 0.15%"))
    }

    @Test
    fun `given a fiat amount when posted then amount and fee keep two decimals in the raw json`() {
        val body = postFee(request()).andReturn().response.contentAsString

        assert(body.contains("\"amount\":1000.00")) { body }
        assert(body.contains("\"fee\":1.50")) { body }
    }

    @Test
    fun `given a crypto amount when posted then amount and fee keep two decimals`() {
        val body =
            postFee(request(amount = "2500.50", assetType = "\"CRYPTO\"", asset = "\"BTC\""))
                .andExpect(status().isOk)
                .andReturn()
                .response.contentAsString

        assert(body.contains("\"amount\":2500.50")) { body }
        assert(body.contains("\"fee\":3.75")) { body }
    }

    @Test
    fun `given a crypto amount with more than two decimals when posted then 400 names the amount field`() {
        postFee(request(amount = "0.00000001", assetType = "\"CRYPTO\"", asset = "\"BTC\""))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.details[0].field").value("amount"))
    }

    @Test
    fun `given a missing field when posted then 400 names the invalid field`() {
        postFee("""{"amount": 1000, "asset": "USD", "asset_type": "FIAT", "type": "Mobile Top Up"}""")
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.details[0].field").value("transaction_id"))
    }

    @Test
    fun `given an unknown asset when posted then 400 is returned`() {
        postFee(request(asset = "\"XYZ\""))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST"))
    }

    @Test
    fun `given a lowercase asset when posted then 400 is returned`() {
        postFee(request(asset = "\"usd\"")).andExpect(status().isBadRequest)
    }

    @Test
    fun `given a missing asset when posted then 400 names the asset field`() {
        postFee("""{"transaction_id": "txn_001", "amount": 1000, "asset_type": "FIAT", "type": "Mobile Top Up"}""")
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.details[0].field").value("asset"))
    }

    @Test
    fun `given an asset that does not match the asset type when posted then 400 names the asset type field`() {
        postFee(request(asset = "\"BTC\""))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.details[0].field").value("asset_type"))
    }

    @Test
    fun `given a euro amount when posted then the euro asset is returned`() {
        postFee(request(asset = "\"EUR\""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.asset").value("EUR"))
    }

    @Test
    fun `given a zero amount when posted then 400 names the amount field`() {
        postFee(request(amount = "0"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.details[0].field").value("amount"))
    }

    @Test
    fun `given a negative amount when posted then 400 is returned`() {
        postFee(request(amount = "-5")).andExpect(status().isBadRequest)
    }

    @Test
    fun `given too many decimals for the asset type when posted then 400 names the amount field`() {
        postFee(request(amount = "10.005"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.details[0].field").value("amount"))
    }

    @Test
    fun `given an unknown type when posted then 400 is returned`() {
        postFee(request(type = "\"Wire Transfer\""))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST"))
    }

    @Test
    fun `given a type with different casing when posted then 400 is returned`() {
        postFee(request(type = "\"mobile top up\"")).andExpect(status().isBadRequest)
    }

    @Test
    fun `given a missing type when posted then 400 names the type field`() {
        postFee("""{"transaction_id": "txn_001", "amount": 1000, "asset": "USD", "asset_type": "FIAT"}""")
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.details[0].field").value("type"))
    }

    @Test
    fun `given the documented example request when posted then the response equals the documented example`() {
        postFee(FeeApiExamples.REQUEST)
            .andExpect(status().isOk)
            .andExpect(content().json(FeeApiExamples.RESPONSE, true))
    }

    @Test
    fun `given an unknown asset type when posted then 400 is returned`() {
        postFee(request(assetType = "\"GOLD\""))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST"))
    }

    @Test
    fun `given malformed json when posted then 400 is returned`() {
        postFee("{not json")
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST"))
    }
}

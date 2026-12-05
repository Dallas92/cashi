package com.cashi.feew.controller

import com.cashi.feew.config.JsonAuthenticationEntryPoint
import com.cashi.feew.config.SecurityConfig
import com.cashi.feew.exception.FeeWorkflowFailedException
import com.cashi.feew.exception.FeeWorkflowUnavailableException
import com.cashi.feew.fee.BillPaymentFeeRule
import com.cashi.feew.fee.InternationalTransferFeeRule
import com.cashi.feew.fee.MobileTopUpFeeRule
import com.cashi.feew.service.FakeFeeWorkflowService
import com.cashi.feew.service.FeeCalculatorService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.stream.Stream
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@WebMvcTest(FeeController::class)
@Import(
    FeeCalculatorService::class,
    MobileTopUpFeeRule::class,
    BillPaymentFeeRule::class,
    InternationalTransferFeeRule::class,
    FakeFeeWorkflowConfig::class,
    SecurityConfig::class,
    JsonAuthenticationEntryPoint::class,
    FeeControllerTest.FixedClockConfig::class,
)
class FeeControllerTest {
    @TestConfiguration
    class FixedClockConfig {
        @Bean
        fun clock(): Clock = Clock.fixed(Instant.parse("2023-08-30T15:42:17.610059Z"), ZoneOffset.UTC)
    }

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var workflow: FakeFeeWorkflowService

    @BeforeEach
    fun resetWorkflow() = workflow.reset()

    private fun postFee(body: String) =
        mockMvc.perform(
            post("/transaction/fee")
                .with(httpBasic("fee-client", "fee-secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body),
        )

    @Test
    fun `given no credentials when a request is posted then 401 and the workflow is not started`() {
        mockMvc
            .perform(post("/transaction/fee").contentType(MediaType.APPLICATION_JSON).content(request()))
            .andExpect(status().isUnauthorized)
            .andExpect(header().exists("WWW-Authenticate"))
            .andExpect(jsonPath("$.error").value("UNAUTHORIZED"))

        assertEquals(0, workflow.calls)
    }

    @Test
    fun `given a wrong password when a request is posted then 401`() {
        mockMvc
            .perform(
                post("/transaction/fee")
                    .with(httpBasic("fee-client", "wrong"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request()),
            ).andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.error").value("UNAUTHORIZED"))

        assertEquals(0, workflow.calls)
    }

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
    fun `given the documented example request when posted then the response equals the documented example`() {
        postFee(FeeApi.REQUEST_EXAMPLE)
            .andExpect(status().isOk)
            .andExpect(content().json(FeeApi.RESPONSE_EXAMPLE, true))
    }

    @Test
    fun `given the workflow is unavailable when a request is posted then 503 workflow unavailable`() {
        workflow.failure = FeeWorkflowUnavailableException("down", RuntimeException("connection refused"))

        postFee(request())
            .andExpect(status().isServiceUnavailable)
            .andExpect(jsonPath("$.error").value("WORKFLOW_UNAVAILABLE"))
    }

    @Test
    fun `given the workflow fails when a request is posted then 500 workflow failed`() {
        workflow.failure = FeeWorkflowFailedException("failed", RuntimeException("terminal"))

        postFee(request())
            .andExpect(status().isInternalServerError)
            .andExpect(jsonPath("$.error").value("WORKFLOW_FAILED"))
    }

    @Test
    fun `given an invalid request when posted then the workflow is not started`() {
        postFee(request(amount = "-5")).andExpect(status().isBadRequest)
        postFee(request(type = "Wire Transfer")).andExpect(status().isBadRequest)

        assertEquals(0, workflow.calls)
    }

    @ParameterizedTest(name = "{0} is a conflict")
    @MethodSource("conflictingRequests")
    fun `given a transaction id already used with other details when posted then 409 conflict`(
        case: String,
        second: String,
    ) {
        postFee(request()).andExpect(status().isOk)

        postFee(second)
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.error").value("TRANSACTION_CONFLICT"))
    }

    @ParameterizedTest(name = "amount {0} repeats the original request")
    @ValueSource(strings = ["1000", "1000.00", "1000.0"])
    fun `given the same details written differently when posted again then the original result is returned`(
        amount: String,
    ) {
        val first =
            postFee(request())
                .andExpect(status().isOk)
                .andReturn()
                .response.contentAsString

        val second =
            postFee(request(amount = amount))
                .andExpect(status().isOk)
                .andReturn()
                .response.contentAsString

        assertEquals(first, second)
    }

    @Test
    fun `given a valid request when posted then the workflow is started once`() {
        postFee(request()).andExpect(status().isOk)

        assertEquals(1, workflow.calls)
    }

    @ParameterizedTest(name = "{0} {1} amount {2} returns amount {3} and fee {4} with two decimals")
    @CsvSource(
        "USD, FIAT, 1000, 1000.00, 1.50",
        "EUR, FIAT, 1000, 1000.00, 1.50",
        "BTC, CRYPTO, 2500.50, 2500.50, 3.75",
        "ETH, CRYPTO, 100, 100.00, 0.15",
        "USDT, CRYPTO, 100.5, 100.50, 0.15",
    )
    fun `given a valid request when posted then asset amount and fee keep two decimals in the raw json`(
        asset: String,
        assetType: String,
        amount: String,
        expectedAmount: String,
        expectedFee: String,
    ) {
        val body =
            postFee(request(asset = asset, assetType = assetType, amount = amount))
                .andExpect(status().isOk)
                .andReturn()
                .response.contentAsString

        assertTrue(body.contains("\"asset\":\"$asset\""), body)
        assertTrue(body.contains("\"amount\":$expectedAmount"), body)
        assertTrue(body.contains("\"fee\":$expectedFee"), body)
    }

    @ParameterizedTest(name = "{0} gives a fee of {1} at rate {2}")
    @CsvSource(
        "Bill Payment, 2.50, 0.0025, Standard fee rate of 0.25%",
        "International Transfer, 15.00, 0.015, Premium fee rate of 1.5%",
    )
    fun `given a supported transaction type when posted then the fee uses that type's rate and description`(
        type: String,
        expectedFee: String,
        expectedRate: String,
        expectedDescription: String,
    ) {
        val body =
            postFee(request(type = type))
                .andExpect(status().isOk)
                .andReturn()
                .response.contentAsString

        assertTrue(body.contains("\"type\":\"$type\""), body)
        assertTrue(body.contains("\"fee\":$expectedFee"), body)
        assertTrue(body.contains("\"rate\":$expectedRate"), body)
        assertTrue(body.contains("\"description\":\"$expectedDescription\""), body)
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("malformedRequests")
    fun `given a request with an invalid enum value or broken json when posted then 400 malformed request`(
        case: String,
        body: String,
    ) {
        postFee(body)
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST"))
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidFieldRequests")
    fun `given a request with an invalid or missing field when posted then 400 names the field`(
        case: String,
        body: String,
        field: String,
    ) {
        postFee(body)
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.details[0].field").value(field))
    }

    companion object {
        private fun request(
            transactionId: String = "txn_001",
            amount: String = "1000",
            asset: String = "USD",
            assetType: String = "FIAT",
            type: String = "Mobile Top Up",
        ) = """
            {"transaction_id": "$transactionId", "amount": $amount, "asset": "$asset",
             "asset_type": "$assetType", "type": "$type"}
            """.trimIndent()

        @JvmStatic
        fun malformedRequests(): Stream<Arguments> =
            Stream.of(
                Arguments.of("unknown asset", request(asset = "XYZ")),
                Arguments.of("lowercase asset", request(asset = "usd")),
                Arguments.of("unknown type", request(type = "Wire Transfer")),
                Arguments.of("type with different casing", request(type = "mobile top up")),
                Arguments.of("unknown asset type", request(assetType = "GOLD")),
                Arguments.of("malformed json", "{not json"),
            )

        @JvmStatic
        fun conflictingRequests(): Stream<Arguments> =
            Stream.of(
                Arguments.of("different amount", request(amount = "2000")),
                Arguments.of("different asset", request(asset = "EUR")),
                Arguments.of("different asset type", request(asset = "BTC", assetType = "CRYPTO")),
                Arguments.of("different type", request(type = "Bill Payment")),
            )

        @JvmStatic
        fun invalidFieldRequests(): Stream<Arguments> =
            Stream.of(
                Arguments.of(
                    "missing transaction id",
                    """{"amount": 1000, "asset": "USD", "asset_type": "FIAT", "type": "Mobile Top Up"}""",
                    "transaction_id",
                ),
                Arguments.of(
                    "missing asset",
                    """{"transaction_id": "txn_001", "amount": 1000, "asset_type": "FIAT", "type": "Mobile Top Up"}""",
                    "asset",
                ),
                Arguments.of(
                    "missing type",
                    """{"transaction_id": "txn_001", "amount": 1000, "asset": "USD", "asset_type": "FIAT"}""",
                    "type",
                ),
                Arguments.of("zero amount", request(amount = "0"), "amount"),
                Arguments.of("negative amount", request(amount = "-5"), "amount"),
                Arguments.of("too many decimals for fiat", request(amount = "10.005"), "amount"),
                Arguments.of(
                    "too many decimals for crypto",
                    request(amount = "0.00000001", asset = "BTC", assetType = "CRYPTO"),
                    "amount",
                ),
                Arguments.of("amount above the maximum", request(amount = "1000000000.01"), "amount"),
                Arguments.of("amount far above the maximum", request(amount = "99999999999999999999"), "amount"),
                Arguments.of("crypto asset with fiat type", request(asset = "BTC"), "asset_type"),
                Arguments.of("fiat asset with crypto type", request(assetType = "CRYPTO"), "asset_type"),
            )
    }
}

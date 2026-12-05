package com.cashi.feew.bdd

import com.cashi.feew.controller.FeeApi
import com.cashi.feew.repository.FeeTransactionRepository
import io.cucumber.datatable.DataTable
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.skyscreamer.jsonassert.JSONAssert
import org.skyscreamer.jsonassert.JSONCompareMode
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.RequestPostProcessor
import tools.jackson.databind.json.JsonMapper
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FeeSteps(
    private val mockMvc: MockMvc,
    private val jsonMapper: JsonMapper,
    private val repository: FeeTransactionRepository,
    private val workflow: InProcessFeeWorkflowService,
    private val chargeService: CountingFeeChargeService,
) {
    private var credentials: RequestPostProcessor? = null
    private val responses = mutableListOf<MvcResult>()

    private val lastResponse get() = responses.last().response
    private val lastBody get() = jsonMapper.readTree(lastResponse.contentAsString)

    @Before
    fun cleanUp() {
        repository.deleteAll()
        workflow.reset()
        chargeService.charges.set(0)
        responses.clear()
        credentials = null
    }

    @After
    fun removeStoredFees() = repository.deleteAll()

    @Given("Restate has forgotten the earlier workflows")
    @When("Restate forgets the earlier workflows")
    fun restateForgets() = workflow.reset()

    @Given("a service client with valid credentials")
    fun validCredentials() {
        credentials = httpBasic("fee-client", "fee-secret")
    }

    @Given("a service client with wrong credentials")
    fun wrongCredentials() {
        credentials = httpBasic("fee-client", "not-the-password")
    }

    @Given("a service client without credentials")
    fun noCredentials() {
        credentials = null
    }

    @When("the client submits this transaction:")
    fun submitTransaction(table: DataTable) {
        submit(toJson(table.asMaps().first()))
    }

    @When("the client submits the same transaction again")
    fun submitAgain() {
        submit(lastRequestBody)
    }

    @When("the client submits the sample request from the challenge")
    fun submitSample() {
        submit(FeeApi.REQUEST_EXAMPLE)
    }

    @When("the client submits this body:")
    fun submitRawBody(body: String) {
        submit(body)
    }

    @Then("the response status is {int}")
    fun status(expected: Int) = assertEquals(expected, lastResponse.status, lastResponse.contentAsString)

    @Then("the fee is {string}")
    fun fee(expected: String) = assertRaw("\"fee\":$expected")

    @Then("the rate is {string}")
    fun rate(expected: String) = assertRaw("\"rate\":$expected")

    @Then("the amount is {string}")
    fun amount(expected: String) = assertRaw("\"amount\":$expected")

    @Then("the state is {string}")
    fun state(expected: String) = assertEquals(expected, lastBody["state"].asString())

    @Then("the description is {string}")
    fun description(expected: String) = assertEquals(expected, lastBody["description"].asString())

    @Then("the error is {string}")
    fun error(expected: String) = assertEquals(expected, lastBody["error"].asString())

    @Then("the error names the field {string}")
    fun errorField(expected: String) = assertEquals(expected, lastBody["details"][0]["field"].asString())

    @Then("the response is exactly the sample response from the challenge")
    fun sampleResponse() =
        JSONAssert.assertEquals(FeeApi.RESPONSE_EXAMPLE, lastResponse.contentAsString, JSONCompareMode.STRICT)

    @Then("both responses are identical")
    fun identicalResponses() {
        assertEquals(2, responses.size)
        assertEquals(responses[0].response.contentAsString, responses[1].response.contentAsString)
    }

    @Then("{int} fee record(s) is/are stored for transaction {string}")
    fun storedCount(
        expected: Int,
        transactionId: String,
    ) = assertEquals(expected, repository.findAll().count { it.transactionId == transactionId })

    @Then("the stored fee for transaction {string} is {string}")
    fun storedFee(
        transactionId: String,
        expected: String,
    ) = assertEquals(
        expected,
        repository
            .findById(transactionId)
            .orElseThrow()
            .fee
            .toPlainString(),
    )

    @Then("the stored state for transaction {string} is {string}")
    fun storedState(
        transactionId: String,
        expected: String,
    ) = assertEquals(
        expected,
        repository
            .findById(transactionId)
            .orElseThrow()
            .state.displayName,
    )

    @Then("the fee was charged {int} time(s)")
    fun charged(expected: Int) = assertEquals(expected, chargeService.charges.get())

    private var lastRequestBody = ""

    private fun submit(body: String) {
        lastRequestBody = body
        val request = post("/transaction/fee").contentType(MediaType.APPLICATION_JSON).content(body)
        credentials?.let { request.with(it) }
        responses += mockMvc.perform(request).andReturn()
    }

    private fun assertRaw(fragment: String) {
        val body = lastResponse.contentAsString
        assertTrue(body.contains(fragment), "Expected $fragment in $body")
    }

    private fun toJson(row: Map<String?, String?>): String =
        row.entries.joinToString(prefix = "{", postfix = "}") { (key, value) ->
            val rendered = if (key == "amount" && value?.toBigDecimalOrNull() != null) value else "\"$value\""
            "\"$key\": $rendered"
        }
}

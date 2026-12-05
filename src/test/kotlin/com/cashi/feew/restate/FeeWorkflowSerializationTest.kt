package com.cashi.feew.restate

import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.TransactionState
import com.cashi.feew.model.TransactionType
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import kotlin.test.assertEquals

class FeeWorkflowSerializationTest {
    private val request =
        FeeWorkflowRequest("txn_001", BigDecimal("1000.00"), Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP)

    @Test
    fun `given a workflow request when it is written and read as json then it is unchanged`() {
        val json = Json.encodeToString(FeeWorkflowRequest.serializer(), request)

        assertEquals(request, Json.decodeFromString(FeeWorkflowRequest.serializer(), json))
    }

    @Test
    fun `given a workflow result when it is written and read as json then amounts keep their scale`() {
        val result =
            FeeWorkflowResult(
                request,
                FeeCalculationSnapshot(
                    BigDecimal("1.50"),
                    BigDecimal("0.0015"),
                    "Standard fee rate of 0.15%",
                    Instant.parse("2023-08-30T15:42:17.610059Z"),
                ),
                "charge_txn_001",
                TransactionState.SETTLED_PENDING_FEE,
            )

        val json = Json.encodeToString(FeeWorkflowResult.serializer(), result)

        assertEquals(result, Json.decodeFromString(FeeWorkflowResult.serializer(), json))
    }
}

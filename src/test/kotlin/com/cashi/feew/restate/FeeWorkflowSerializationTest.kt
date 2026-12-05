package com.cashi.feew.restate

import com.cashi.feew.entity.FeeTransactionEntity
import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.TransactionState
import com.cashi.feew.model.TransactionType
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull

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
                ),
                Instant.parse("2023-08-30T15:42:17.610059Z"),
                "charge_txn_001",
                TransactionState.SETTLED_PENDING_FEE,
            )

        val json = Json.encodeToString(FeeWorkflowResult.serializer(), result)

        assertEquals(result, Json.decodeFromString(FeeWorkflowResult.serializer(), json))
    }

    @Test
    fun `given a stored fee when it is turned into a workflow result then it matches the original response`() {
        val entity =
            FeeTransactionEntity(
                "txn_001",
                BigDecimal("1000.00"),
                Asset.USD,
                AssetType.FIAT,
                TransactionType.MOBILE_TOP_UP,
                BigDecimal("1.50"),
                BigDecimal("0.001500"),
                TransactionState.SETTLED_PENDING_FEE,
                "Standard fee rate of 0.15%",
                Instant.parse("2023-08-30T15:42:17.610059Z"),
            )

        val result = FeeWorkflowResult.of(entity, "charge_txn_001")

        assertEquals(request, result.transaction)
        assertEquals(BigDecimal("1.50"), result.calculation.fee)
        assertEquals(BigDecimal("0.0015"), result.calculation.rate)
        assertEquals(Instant.parse("2023-08-30T15:42:17.610059Z"), result.createdAt)
        assertEquals("charge_txn_001", result.chargeReference)
        assertEquals(TransactionState.SETTLED_PENDING_FEE, result.state)
    }

    @Test
    fun `given no stored fee when the lookup result is written and read as json then it stays empty`() {
        val json = Json.encodeToString(ExistingFee.serializer(), ExistingFee(null))

        assertNull(Json.decodeFromString(ExistingFee.serializer(), json).result)
    }
}

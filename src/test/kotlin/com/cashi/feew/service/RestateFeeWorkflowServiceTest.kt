package com.cashi.feew.service

import com.cashi.feew.exception.FeeWorkflowUnavailableException
import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import dev.restate.client.Client
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.Duration

class RestateFeeWorkflowServiceTest {
    private val transaction =
        FeeTransaction("txn_001", BigDecimal("1000"), Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP)

    @Test
    fun `given restate is not reachable when a transaction is processed then the workflow is reported unavailable`() {
        val service = RestateFeeWorkflowService(Client.connect("http://localhost:1"), Duration.ofSeconds(5))

        assertThrows<FeeWorkflowUnavailableException> { service.process(transaction) }
    }
}

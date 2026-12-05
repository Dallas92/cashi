package com.cashi.feew.service

import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.assertEquals

class FeeChargeServiceTest {
    @Test
    fun `given a transaction when its fee is charged then the charge reference names the transaction`() {
        val reference = FeeChargeService().charge("txn_001", BigDecimal("1.50"))

        assertEquals("charge_txn_001", reference)
    }
}

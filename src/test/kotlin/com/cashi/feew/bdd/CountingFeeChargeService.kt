package com.cashi.feew.bdd

import com.cashi.feew.service.FeeChargeService
import java.math.BigDecimal
import java.util.concurrent.atomic.AtomicInteger

class CountingFeeChargeService : FeeChargeService() {
    val charges = AtomicInteger()

    override fun charge(
        transactionId: String,
        fee: BigDecimal,
    ): String {
        charges.incrementAndGet()
        return super.charge(transactionId, fee)
    }
}

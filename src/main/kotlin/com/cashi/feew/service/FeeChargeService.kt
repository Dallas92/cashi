package com.cashi.feew.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.math.BigDecimal

/** Simulated charge: there is no payment system in the challenge, so this only returns a reference. */
@Service
class FeeChargeService {
    private val log = LoggerFactory.getLogger(javaClass)

    fun referenceFor(transactionId: String): String = "charge_$transactionId"

    fun charge(
        transactionId: String,
        fee: BigDecimal,
    ): String {
        log.info("Charging fee {} for transaction {}", fee, transactionId)
        return referenceFor(transactionId)
    }
}

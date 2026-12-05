package com.cashi.feew.bdd

import com.cashi.feew.service.FeeCalculatorService
import com.cashi.feew.service.FeeTransactionService
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@TestConfiguration
class BddTestConfig {
    @Bean
    @Primary
    fun fixedClock(): Clock = Clock.fixed(Instant.parse("2023-08-30T15:42:17.610059Z"), ZoneOffset.UTC)

    @Bean
    @Primary
    fun countingChargeService() = CountingFeeChargeService()

    @Bean
    @Primary
    fun inProcessWorkflowService(
        calculator: FeeCalculatorService,
        chargeService: CountingFeeChargeService,
        transactionService: FeeTransactionService,
    ) = InProcessFeeWorkflowService(calculator, chargeService, transactionService)
}

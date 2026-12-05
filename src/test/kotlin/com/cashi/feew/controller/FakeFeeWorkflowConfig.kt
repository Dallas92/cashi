package com.cashi.feew.controller

import com.cashi.feew.service.FakeFeeWorkflowService
import com.cashi.feew.service.FeeCalculatorService
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class FakeFeeWorkflowConfig {
    @Bean
    fun fakeFeeWorkflowService(calculator: FeeCalculatorService) = FakeFeeWorkflowService(calculator)
}

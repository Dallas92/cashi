package com.cashi.feew.service

import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.restate.FeeWorkflowResult

interface FeeWorkflowService {
    fun process(transaction: FeeTransaction): FeeWorkflowResult
}

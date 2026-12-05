package com.cashi.feew.service

import com.cashi.feew.exception.FeeWorkflowFailedException
import com.cashi.feew.exception.FeeWorkflowUnavailableException
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.restate.FeeWorkflow
import com.cashi.feew.restate.FeeWorkflowRequest
import com.cashi.feew.restate.FeeWorkflowResult
import dev.restate.client.Client
import dev.restate.client.IngressException
import dev.restate.client.kotlin.attachSuspend
import dev.restate.client.kotlin.toWorkflow
import dev.restate.client.kotlin.workflowHandle
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.Duration
import kotlin.time.toKotlinDuration

@Service
class RestateFeeWorkflowService(
    private val client: Client,
    @Value("\${fee.workflow.timeout}") private val timeout: Duration,
) : FeeWorkflowService {
    override fun process(transaction: FeeTransaction): FeeWorkflowResult =
        try {
            runBlocking { withTimeout(timeout.toKotlinDuration()) { submitAndAwait(transaction) } }
        } catch (e: TimeoutCancellationException) {
            throw FeeWorkflowUnavailableException("The fee workflow did not answer within $timeout", e)
        } catch (e: IngressException) {
            if (e.statusCode in TERMINAL_FAILURE_STATUSES) {
                throw FeeWorkflowFailedException("The fee workflow failed: ${e.message}", e)
            }
            throw FeeWorkflowUnavailableException("The fee workflow is unavailable: ${e.message}", e)
        } catch (e: Exception) {
            throw FeeWorkflowUnavailableException("The fee workflow is unavailable: ${e.message}", e)
        }

    private suspend fun submitAndAwait(transaction: FeeTransaction): FeeWorkflowResult {
        val key = transaction.transactionId
        client
            .toWorkflow<FeeWorkflow>(key)
            .request { run(FeeWorkflowRequest.of(transaction)) }
            .send()
        return client
            .workflowHandle<FeeWorkflowResult>(WORKFLOW_NAME, key)
            .attachSuspend()
            .response()
    }

    private companion object {
        const val WORKFLOW_NAME = "FeeWorkflow"
        val TERMINAL_FAILURE_STATUSES = 400..499
    }
}

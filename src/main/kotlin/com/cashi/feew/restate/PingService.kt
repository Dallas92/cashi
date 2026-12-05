package com.cashi.feew.restate

import dev.restate.sdk.annotation.Handler
import dev.restate.sdk.springboot.RestateService

@RestateService
class PingService {
    @Handler
    suspend fun ping(): String = "pong"
}

package com.cashi.feew.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("restate.registration")
data class RestateRegistrationProperties(
    val enabled: Boolean,
    val adminUrl: String,
    val serviceUri: String,
)

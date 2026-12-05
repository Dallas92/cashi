package com.cashi.feew.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.DefaultValue

@ConfigurationProperties("restate.registration")
data class RestateRegistrationProperties(
    @DefaultValue("true") val enabled: Boolean,
    @DefaultValue("http://localhost:9070") val adminUrl: String,
    @DefaultValue("http://host.docker.internal:9080") val serviceUri: String,
)

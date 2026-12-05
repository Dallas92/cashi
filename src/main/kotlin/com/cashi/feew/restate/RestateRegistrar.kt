package com.cashi.feew.restate

import com.cashi.feew.config.RestateRegistrationProperties
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
@EnableConfigurationProperties(RestateRegistrationProperties::class)
class RestateRegistrar(
    private val properties: RestateRegistrationProperties,
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        if (!properties.enabled) return
        try {
            RestClient
                .create(properties.adminUrl)
                .post()
                .uri("/deployments")
                .body(mapOf("uri" to properties.serviceUri, "force" to true))
                .retrieve()
                .toBodilessEntity()
            log.info("Registered {} with Restate at {}", properties.serviceUri, properties.adminUrl)
        } catch (e: Exception) {
            log.warn("Could not register with Restate at {}: {}", properties.adminUrl, e.message)
        }
    }
}

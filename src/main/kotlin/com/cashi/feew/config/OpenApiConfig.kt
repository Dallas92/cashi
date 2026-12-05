package com.cashi.feew.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {
    @Bean
    fun openApi(): OpenAPI =
        OpenAPI()
            .components(
                Components().addSecuritySchemes(
                    BASIC_AUTH,
                    SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic").description("Basic authentication"),
                ),
            ).addSecurityItem(SecurityRequirement().addList(BASIC_AUTH))
            .info(
                Info()
                    .title("Fee Workflow Service")
                    .version("v1")
                    .description("Calculates, charges and records the fee for a transaction."),
            )

    private companion object {
        const val BASIC_AUTH = "basicAuth"
    }
}

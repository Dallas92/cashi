package com.cashi.feew.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(properties = ["springdoc.api-docs.enabled=false", "springdoc.swagger-ui.enabled=false"])
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SwaggerToggleTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `given swagger is disabled when api docs are requested then they are not served`() {
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isNotFound)
    }

    @Test
    fun `given swagger is disabled when swagger ui is requested then it is not served`() {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isNotFound)
    }
}

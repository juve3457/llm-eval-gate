package com.portfolio.llmeval.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun openApi(): OpenAPI =
        OpenAPI().info(
            Info()
                .title("LLM Evaluation & CI Regression Gate API")
                .description("Dataset, golden-case, evaluation-run, and CI regression-gate API")
                .version("1.0.0")
        )
}

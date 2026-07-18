package com.enterprise.knowledge.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    private static final String BEARER_AUTHENTICATION = "bearerAuth";

    @Bean
    OpenAPI enterpriseKnowledgeAssistantOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Enterprise Knowledge Assistant API")
                        .version("v1")
                        .description("Secure APIs for enterprise document retrieval and AI-assisted chat."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTHENTICATION))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes(BEARER_AUTHENTICATION, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}

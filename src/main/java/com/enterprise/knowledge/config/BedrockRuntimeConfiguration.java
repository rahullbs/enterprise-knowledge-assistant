package com.enterprise.knowledge.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;

@Configuration
public class BedrockRuntimeConfiguration {

    @Bean
    BedrockRuntimeClient bedrockRuntimeClient(ApplicationProperties applicationProperties) {
        return BedrockRuntimeClient.builder()
                .region(Region.of(applicationProperties.ai().region()))
                .build();
    }
}

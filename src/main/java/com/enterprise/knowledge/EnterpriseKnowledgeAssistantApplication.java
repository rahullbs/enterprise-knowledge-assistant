package com.enterprise.knowledge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EnterpriseKnowledgeAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnterpriseKnowledgeAssistantApplication.class, args);
    }
}

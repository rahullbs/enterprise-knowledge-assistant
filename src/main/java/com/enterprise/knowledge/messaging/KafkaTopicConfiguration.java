package com.enterprise.knowledge.messaging;

import com.enterprise.knowledge.config.ApplicationProperties;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfiguration {

    @Bean
    NewTopic documentUploadedTopic(ApplicationProperties properties) {
        return TopicBuilder.name(properties.messaging().documentUploadedTopic())
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic documentTextExtractedTopic(ApplicationProperties properties) {
        return TopicBuilder.name(properties.messaging().documentTextExtractedTopic())
                .partitions(3)
                .replicas(1)
                .build();
    }
}

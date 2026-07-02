package com.example.pharmacyservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic medicineStockEvents() {
        return TopicBuilder.name("medicine-stock-events")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic medicinePriceUpdates() {
        return TopicBuilder.name("medicine-price-updates")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic pharmacyNotifications() {
        return TopicBuilder.name("pharmacy-notifications")
                .partitions(2)
                .replicas(1)
                .build();
    }
}

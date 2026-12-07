package com.orderprocessing.orderservice.config;

import com.orderprocessing.orderservice.kafka.dto.InventoryResultEvent;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public ConsumerFactory<String, InventoryResultEvent> consumerFactory(KafkaProperties properties) {
        // This line cleanly reads everything from your application.properties file
        Map<String, Object> props = properties.buildConsumerProperties();
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, InventoryResultEvent> kafkaListenerContainerFactory(
            ConsumerFactory<String, InventoryResultEvent> consumerFactory) {
        
        ConcurrentKafkaListenerContainerFactory<String, InventoryResultEvent> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }
}

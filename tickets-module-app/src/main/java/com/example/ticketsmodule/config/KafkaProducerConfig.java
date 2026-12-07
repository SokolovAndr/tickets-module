package com.example.ticketsmodule.config;

import com.example.ticketsmodule.impl.event.order.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

@Configuration
public class KafkaProducerConfig {

    // 1. Базовый ProducerFactory (использует ObjectMapper)
    private <T> ProducerFactory<String, T> createProducerFactory(
            KafkaProperties kafkaProperties, ObjectMapper objectMapper) {
        JsonSerializer<T> jsonSerializer = new JsonSerializer<>(objectMapper);
        jsonSerializer.setAddTypeInfo(false);
        DefaultKafkaProducerFactory<String, T> factory =
                new DefaultKafkaProducerFactory<>(kafkaProperties.buildProducerProperties(null));
        factory.setValueSerializer(jsonSerializer);
        return factory;
    }

    // 2. Шаблон для заказов
    @Bean
    public KafkaTemplate<String, OrderEvent> orderKafkaTemplate(
            KafkaProperties kafkaProperties, ObjectMapper objectMapper) {
        return new KafkaTemplate<>(createProducerFactory(kafkaProperties, objectMapper));
    }

    // 3. Здесь будут остальные
}
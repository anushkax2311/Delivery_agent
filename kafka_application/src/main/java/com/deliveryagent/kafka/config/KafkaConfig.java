package com.deliveryagent.kafka.config;

import com.deliveryagent.kafka.model.DeliveryLocation;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    // ─── Topic Definitions ────────────────────────────────────────────────────

    @Bean
    public NewTopic deliveryLocationTopic() {
        return TopicBuilder.name(KafkaTopics.DELIVERY_LOCATION)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic deliveryNotificationsTopic() {
        return TopicBuilder.name(KafkaTopics.DELIVERY_NOTIFICATIONS)
                .partitions(2)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic locationAnalyticsTopic() {
        return TopicBuilder.name(KafkaTopics.LOCATION_ANALYTICS)
                .partitions(1)
                .replicas(1)
                .build();
    }

    // ─── Producer Configuration ───────────────────────────────────────────────

    @Bean
    public ProducerFactory<String, DeliveryLocation> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        // Reliability settings
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        config.put(ProducerConfig.RETRIES_CONFIG, 3);
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, DeliveryLocation> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    // ─── Consumer Configuration ───────────────────────────────────────────────

    @Bean
    public ConsumerFactory<String, DeliveryLocation> consumerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, KafkaTopics.CONSUMER_GROUP_TRACKING);
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "com.deliveryagent.*");
        config.put(JsonDeserializer.VALUE_DEFAULT_TYPE, DeliveryLocation.class.getName());
        return new DefaultKafkaConsumerFactory<>(config);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, DeliveryLocation>
    kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, DeliveryLocation> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        factory.setConcurrency(3); // One thread per partition
        return factory;
    }
}

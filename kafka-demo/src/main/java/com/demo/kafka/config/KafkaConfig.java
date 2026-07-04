package com.demo.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    public static final String ORDERS_TOPIC = "orders";
    public static final String PROCESSED_ORDERS_TOPIC = "processed-orders";
    public static final String DLT_TOPIC = "orders.DLT";

    @Bean
    public NewTopic ordersTopic() {
        return TopicBuilder.name(ORDERS_TOPIC)
                .partitions(3)
                .replicas(1) // EmbeddedKafka supports 1 replica
                .build();
    }

    @Bean
    public NewTopic processedOrdersTopic() {
        return TopicBuilder.name(PROCESSED_ORDERS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * Configures the DefaultErrorHandler for @KafkaListener containers.
     * 
     * INTERVIEW FOCUS:
     * - Retries and Backoff: Configures a FixedBackOff of 1 second with 2 retries (3 attempts total).
     * - Dead Letter Queue (DLQ): If all retries fail, DeadLetterPublishingRecoverer publishes 
     *   the failed record to a DLQ topic named <original-topic>.DLT (e.g. orders.DLT).
     * - Exception Headers: Automatically appends diagnostic headers (e.g. exception type, 
     *   message, and stack trace) to the DLT message payload.
     */
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> template) {
        // Create DLQ recoverer which publishes to <topic>.DLT by default
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template);
        
        // Define FixedBackOff: 1000ms delay, max 2 retry attempts
        FixedBackOff backOff = new FixedBackOff(1000L, 2L);
        
        return new DefaultErrorHandler(recoverer, backOff);
    }
}

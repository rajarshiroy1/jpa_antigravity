package com.demo.kafka.streams;

import com.demo.kafka.config.KafkaConfig;
import com.demo.kafka.dto.OrderEvent;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JsonSerde;

@Configuration
@EnableKafkaStreams
public class OrderProcessingStreams {

    /**
     * Defines the Kafka Streams processing topology.
     * Spring Boot automatically detects this bean and registers it in the Streams lifecycle.
     * 
     * INTERVIEW FOCUS:
     * - Stateless operations: filter, mapValues (do not require state stores or changelog topics).
     * - Serialization: Consumed/Produced Serdes configuration.
     * - KStream vs KTable: KStream represents an insert-only event stream; KTable represents 
     *   an update-stream (changelog) where only the latest value per key is stored.
     */
    @Bean
    public KStream<String, OrderEvent> kStream(StreamsBuilder streamsBuilder) {
        JsonSerde<OrderEvent> orderEventSerde = new JsonSerde<>(OrderEvent.class);
        
        // 1. Consume from source topic "orders"
        KStream<String, OrderEvent> stream = streamsBuilder.stream(
                KafkaConfig.ORDERS_TOPIC, 
                Consumed.with(Serdes.String(), orderEventSerde)
        );

        // 2. Perform Transformations
        KStream<String, OrderEvent> processedStream = stream
                // Filter out low-value orders (under $10)
                .filter((key, value) -> value != null && value.getAmount() >= 10.0)
                // Mutate state / enrich record
                .mapValues(value -> {
                    value.setStatus("PROCESSED");
                    return value;
                });

        // 3. Write results to sink topic "processed-orders"
        processedStream.to(
                KafkaConfig.PROCESSED_ORDERS_TOPIC, 
                Produced.with(Serdes.String(), orderEventSerde)
        );

        return processedStream;
    }
}

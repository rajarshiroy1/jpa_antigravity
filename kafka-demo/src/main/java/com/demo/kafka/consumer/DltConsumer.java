package com.demo.kafka.consumer;

import com.demo.kafka.config.KafkaConfig;
import com.demo.kafka.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class DltConsumer {

    private static final Logger log = LoggerFactory.getLogger(DltConsumer.class);

    private final List<OrderEvent> dltOrders = new CopyOnWriteArrayList<>();

    /**
     * Consumes failed records forwarded to the Dead Letter Topic (orders.DLT).
     * 
     * INTERVIEW FOCUS:
     * - Accessing diagnostic headers: Spring Kafka decorates DLT records with details 
     *   on what went wrong, including exception messages, class names, stack traces, and 
     *   original offsets/partitions.
     */
    @KafkaListener(topics = KafkaConfig.DLT_TOPIC, groupId = "dlt-group")
    public void consumeDlt(
            @Payload OrderEvent event,
            @Header(name = "KafkaHeaders.exception_message", required = false) String exceptionMessage,
            @Header(name = "KafkaHeaders.original_topic", required = false) String originalTopic,
            @Header(name = "KafkaHeaders.original_partition", required = false) byte[] originalPartitionBytes,
            @Header(name = "KafkaHeaders.original_offset", required = false) byte[] originalOffsetBytes) {

        log.error("[DLT Consumer] Received failed order event: {}", event);
        log.error("[DLT Consumer]   Reason: {}", exceptionMessage);
        log.error("[DLT Consumer]   Original Topic: {}", originalTopic);

        dltOrders.add(event);
    }

    public List<OrderEvent> getDltOrders() {
        return dltOrders;
    }

    public void clear() {
        dltOrders.clear();
    }
}

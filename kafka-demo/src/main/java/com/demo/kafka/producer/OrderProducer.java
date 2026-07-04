package com.demo.kafka.producer;

import com.demo.kafka.config.KafkaConfig;
import com.demo.kafka.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class OrderProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publishes an order event asynchronously and logs result via callback.
     * 
     * INTERVIEW FOCUS:
     * - Asynchronous sends: Crucial for high throughput.
     * - CompletableFuture callback handling.
     */
    public void sendOrder(OrderEvent event) {
        log.info("[Producer] Sending order event: {}", event);
        
        CompletableFuture<SendResult<String, OrderEvent>> future = 
                kafkaTemplate.send(KafkaConfig.ORDERS_TOPIC, event.getOrderId(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("[Producer] Successfully sent order [{}] to partition [{}] with offset [{}]",
                        event.getOrderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("[Producer] Failed to send order [{}] due to error: {}",
                        event.getOrderId(), ex.getMessage());
            }
        });
    }
}

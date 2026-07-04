package com.demo.kafka.consumer;

import com.demo.kafka.config.KafkaConfig;
import com.demo.kafka.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

@Service
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    // Thread-safe list to hold received messages for verification in tests
    private final List<OrderEvent> receivedOrders = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = KafkaConfig.ORDERS_TOPIC, groupId = "order-group")
    public void consumeOrder(
            @Payload OrderEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.info("[Consumer] Received event: {} from partition: {} at offset: {}", 
                event, partition, offset);

        // Simulate failure trigger for testing exception handling and DLT routing
        if (event.getProduct() != null && event.getProduct().contains("invalid-item")) {
            log.warn("[Consumer] Product [{}] is invalid! Simulating exception for ID: {}", 
                    event.getProduct(), event.getOrderId());
            throw new IllegalArgumentException("Invalid product name: " + event.getProduct());
        }

        receivedOrders.add(event);
        log.info("[Consumer] Order [{}] successfully processed and saved.", event.getOrderId());
    }

    public List<OrderEvent> getReceivedOrders() {
        return receivedOrders;
    }

    public void clear() {
        receivedOrders.clear();
    }
}

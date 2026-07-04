package com.demo.kafka;

import com.demo.kafka.config.KafkaConfig;
import com.demo.kafka.consumer.DltConsumer;
import com.demo.kafka.consumer.OrderConsumer;
import com.demo.kafka.dto.OrderEvent;
import com.demo.kafka.producer.OrderProducer;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.kafka.streams.bootstrap-servers=${spring.kafka.bootstrap-servers}",
        "spring.kafka.streams.properties.commit.interval.ms=100"
})
@EmbeddedKafka(
        partitions = 3, 
        topics = {KafkaConfig.ORDERS_TOPIC, KafkaConfig.PROCESSED_ORDERS_TOPIC, KafkaConfig.DLT_TOPIC},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
@DirtiesContext
class KafkaDemoApplicationTests {

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private OrderProducer orderProducer;

    @Autowired
    private OrderConsumer orderConsumer;

    @Autowired
    private DltConsumer dltConsumer;

    @BeforeEach
    void setUp() {
        orderConsumer.clear();
        dltConsumer.clear();
    }

    @Test
    void testProducerConsumerFlowAndStreamsPipeline() throws Exception {
        String orderId = UUID.randomUUID().toString();
        OrderEvent orderEvent = OrderEvent.builder()
                .orderId(orderId)
                .product("Laptop")
                .amount(1200.0)
                .status("NEW")
                .build();

        // 1. Send order event
        orderProducer.sendOrder(orderEvent);

        // 2. Poll and verify OrderConsumer consumed the message
        boolean consumed = false;
        for (int i = 0; i < 15; i++) {
            if (!orderConsumer.getReceivedOrders().isEmpty()) {
                consumed = true;
                break;
            }
            Thread.sleep(1000);
        }
        assertTrue(consumed, "Order should have been consumed by OrderConsumer");
        assertThat(orderConsumer.getReceivedOrders().get(0).getOrderId()).isEqualTo(orderId);

        // 3. Verify Kafka Streams processed the message (amount >= 10.0 so it should process and route to processed-orders)
        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps("streams-verifier", "true", embeddedKafkaBroker);
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        
        DefaultKafkaConsumerFactory<String, OrderEvent> consumerFactory = 
                new DefaultKafkaConsumerFactory<>(consumerProps, new StringDeserializer(), new JsonDeserializer<>(OrderEvent.class));
        
        Consumer<String, OrderEvent> consumer = consumerFactory.createConsumer();
        consumer.subscribe(Collections.singletonList(KafkaConfig.PROCESSED_ORDERS_TOPIC));

        ConsumerRecord<String, OrderEvent> foundRecord = null;
        for (int i = 0; i < 15; i++) {
            ConsumerRecords<String, OrderEvent> records = consumer.poll(Duration.ofSeconds(1));
            for (ConsumerRecord<String, OrderEvent> record : records) {
                if (record.value().getOrderId().equals(orderId)) {
                    foundRecord = record;
                    break;
                }
            }
            if (foundRecord != null) {
                break;
            }
        }

        assertThat(foundRecord).isNotNull();
        assertThat(foundRecord.value().getOrderId()).isEqualTo(orderId);
        assertThat(foundRecord.value().getStatus()).isEqualTo("PROCESSED");
        
        consumer.close();
    }

    @Test
    void testDltRoutingOnException() throws Exception {
        String orderId = UUID.randomUUID().toString();
        // Product contains "invalid-item" which triggers Exception in OrderConsumer
        OrderEvent orderEvent = OrderEvent.builder()
                .orderId(orderId)
                .product("invalid-item-phone")
                .amount(500.0)
                .status("NEW")
                .build();

        // 1. Send invalid order event
        orderProducer.sendOrder(orderEvent);

        // 2. Poll and verify DltConsumer received the failed message after exhaustion of retries
        boolean routedToDlt = false;
        for (int i = 0; i < 15; i++) {
            if (!dltConsumer.getDltOrders().isEmpty()) {
                routedToDlt = true;
                break;
            }
            Thread.sleep(1000);
        }
        assertTrue(routedToDlt, "Message should have been routed to DLT");
        assertThat(dltConsumer.getDltOrders().get(0).getOrderId()).isEqualTo(orderId);

        // The normal consumer should not have successfully saved this order
        assertThat(orderConsumer.getReceivedOrders()).isEmpty();
    }
}

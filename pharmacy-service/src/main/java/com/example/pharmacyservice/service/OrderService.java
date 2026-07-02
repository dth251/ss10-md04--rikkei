package com.example.pharmacyservice.service;

import com.example.pharmacyservice.dto.OrderEvent;
import com.example.pharmacyservice.dto.OrderRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final String TOPIC_NAME = "medicine-stock-events";

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderService(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public OrderEvent processOrder(OrderRequest request) {
        String orderId = request.getOrderId();
        if (orderId == null || orderId.trim().isEmpty()) {
            orderId = UUID.randomUUID().toString();
        }

        OrderEvent event = new OrderEvent(
                orderId,
                request.getMedicineId(),
                request.getQuantity(),
                System.currentTimeMillis()
        );

        log.info("Sending OrderEvent to topic: {} with key (medicineId): {}", TOPIC_NAME, event.getMedicineId());
        
        // Use medicineId as key to ensure ordering/partition routing
        kafkaTemplate.send(TOPIC_NAME, event.getMedicineId(), event);

        return event;
    }
}

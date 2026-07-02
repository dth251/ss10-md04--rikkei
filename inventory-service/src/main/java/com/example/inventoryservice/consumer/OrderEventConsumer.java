package com.example.inventoryservice.consumer;

import com.example.inventoryservice.dto.OrderEvent;
import com.example.inventoryservice.repository.MedicineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final MedicineRepository medicineRepository;

    public OrderEventConsumer(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @KafkaListener(topics = "medicine-stock-events", groupId = "inventory-group")
    public void consumeOrderEvent(OrderEvent event) {
        log.info("Received OrderEvent from Kafka: {}", event);
        try {
            int updatedRows = medicineRepository.decreaseStock(event.getMedicineId(), event.getQuantity());
            if (updatedRows > 0) {
                log.info("Successfully updated inventory. Reduced stock of medicineId {} by quantity {}", 
                        event.getMedicineId(), event.getQuantity());
            } else {
                log.warn("Medicine ID {} not found in inventory. Stock update skipped.", event.getMedicineId());
            }
        } catch (Exception e) {
            log.error("Failed to update inventory for event: {}. Error: {}", event, e.getMessage(), e);
        }
    }
}

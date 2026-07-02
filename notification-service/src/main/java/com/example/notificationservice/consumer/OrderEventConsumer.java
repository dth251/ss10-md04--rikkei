package com.example.notificationservice.consumer;

import com.example.notificationservice.dto.OrderEvent;
import com.example.notificationservice.entity.MedicineInfo;
import com.example.notificationservice.repository.MedicineInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final MedicineInfoRepository medicineInfoRepository;

    public OrderEventConsumer(MedicineInfoRepository medicineInfoRepository) {
        this.medicineInfoRepository = medicineInfoRepository;
    }

    @KafkaListener(topics = "medicine-stock-events", groupId = "notification-group")
    public void consumeOrderEvent(OrderEvent event, @Header(KafkaHeaders.RECEIVED_KEY) String key) {
        System.out.println("Đã gửi đơn hàng: " + event.getOrderId() + " với Key: " + key);
        
        // This findById triggers the Hibernate SQL print: select id, description, ... from medicinse
        Optional<MedicineInfo> medicineOpt = medicineInfoRepository.findById(event.getMedicineId());
        
        System.out.println("Đã gửi thông báo tới email khách hàng");
        log.info("Hóa đơn cho đơn hàng {} đã được gửi tới khách hàng", event.getOrderId());
    }
}

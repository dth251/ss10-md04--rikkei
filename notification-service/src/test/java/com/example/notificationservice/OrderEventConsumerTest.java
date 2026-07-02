package com.example.notificationservice;

import com.example.notificationservice.consumer.OrderEventConsumer;
import com.example.notificationservice.dto.OrderEvent;
import com.example.notificationservice.entity.MedicineInfo;
import com.example.notificationservice.repository.MedicineInfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderEventConsumerTest {

    @Mock
    private MedicineInfoRepository medicineInfoRepository;

    private OrderEventConsumer orderEventConsumer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderEventConsumer = new OrderEventConsumer(medicineInfoRepository);
    }

    @Test
    void testConsumeOrderEvent_QueriesDatabase() {
        OrderEvent event = new OrderEvent("ord-123", "med-002", 5, System.currentTimeMillis());
        MedicineInfo medInfo = new MedicineInfo("med-002", "Panadol info", "Panadol", 20000, 150);
        when(medicineInfoRepository.findById("med-002")).thenReturn(Optional.of(medInfo));

        orderEventConsumer.consumeOrderEvent(event, "med-002");

        verify(medicineInfoRepository).findById("med-002");
    }
}

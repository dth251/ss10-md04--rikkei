package com.example.inventoryservice;

import com.example.inventoryservice.consumer.OrderEventConsumer;
import com.example.inventoryservice.dto.OrderEvent;
import com.example.inventoryservice.repository.MedicineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderEventConsumerTest {

    @Mock
    private MedicineRepository medicineRepository;

    private OrderEventConsumer orderEventConsumer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderEventConsumer = new OrderEventConsumer(medicineRepository);
    }

    @Test
    void testConsumeOrderEvent_DeductsStock() {
        OrderEvent event = new OrderEvent("ord-123", "med-002", 10, System.currentTimeMillis());
        when(medicineRepository.decreaseStock("med-002", 10)).thenReturn(1);

        orderEventConsumer.consumeOrderEvent(event);

        verify(medicineRepository).decreaseStock("med-002", 10);
    }
}

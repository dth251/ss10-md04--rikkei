package com.example.pharmacyservice;

import com.example.pharmacyservice.dto.OrderEvent;
import com.example.pharmacyservice.dto.OrderRequest;
import com.example.pharmacyservice.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class OrderServiceTest {

    @Mock
    private KafkaTemplate<String, OrderEvent> kafkaTemplate;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderService(kafkaTemplate);
    }

    @Test
    void testProcessOrder_WithKeyAndEvent() {
        OrderRequest request = new OrderRequest();
        request.setOrderId("order-123");
        request.setMedicineId("med-456");
        request.setQuantity(5);

        OrderEvent event = orderService.processOrder(request);

        assertNotNull(event);
        assertEquals("order-123", event.getOrderId());
        assertEquals("med-456", event.getMedicineId());
        assertEquals(5, event.getQuantity());
        assertTrue(event.getTimestamp() > 0);

        // Verify that the event is sent to the correct topic, with medicineId as the key
        ArgumentCaptor<OrderEvent> eventCaptor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(kafkaTemplate).send(eq("medicine-stock-events"), eq("med-456"), eventCaptor.capture());

        OrderEvent sentEvent = eventCaptor.getValue();
        assertEquals("order-123", sentEvent.getOrderId());
        assertEquals("med-456", sentEvent.getMedicineId());
        assertEquals(5, sentEvent.getQuantity());
    }
}

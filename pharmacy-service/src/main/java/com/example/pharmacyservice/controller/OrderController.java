package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.OrderEvent;
import com.example.pharmacyservice.dto.OrderRequest;
import com.example.pharmacyservice.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(@RequestBody OrderRequest request) {
        OrderEvent event = orderService.processOrder(request);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("message", "Thanh toán thành công và đã gửi sự kiện lên Kafka");
        response.put("data", event);

        return ResponseEntity.ok(response);
    }
}

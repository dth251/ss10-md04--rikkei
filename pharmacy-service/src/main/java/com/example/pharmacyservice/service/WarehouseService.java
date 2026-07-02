package com.example.pharmacyservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WarehouseService {

    private static final Logger log = LoggerFactory.getLogger(WarehouseService.class);
    private final RestTemplate restTemplate;

    public WarehouseService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "warehouseCB", fallbackMethod = "checkWarehouseFallback")
    public String checkInventory(String medicineId) {
        log.info("Attempting to call warehouse-service for medicineId: {}", medicineId);
        String url = "http://localhost:8081/warehouse/check?id=" + medicineId;
        return restTemplate.getForObject(url, String.class);
    }

    public String checkWarehouseFallback(String medicineId, Exception e) {
        log.warn("Circuit Breaker fallback triggered! Reason: {}", e.getMessage());
        return "Không thể kết nối kho tổng. Hệ thống sẽ sử dụng dữ liệu tồn kho cục bộ để tiếp tục giao dịch";
    }
}

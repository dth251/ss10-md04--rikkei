package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.BillRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RefreshScope
@RestController
@RequestMapping("/api/v1/bill")
public class BillController {

    @Value("${pharmacy.vat-rate:10.0}")
    private double vatRate;

    @PostMapping
    public Map<String, Object> calculateBill(@RequestBody BillRequest request) {
        double amount = request.getAmount();
        double vatAmount = amount * (vatRate / 100.0);
        double total = amount + vatAmount;

        Map<String, Object> response = new HashMap<>();
        response.put("amount", amount);
        response.put("vatRate", vatRate);
        response.put("vatAmount", vatAmount);
        response.put("total", total);

        return response;
    }
}

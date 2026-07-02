package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.service.WarehouseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InventoryController {

    private final WarehouseService warehouseService;

    public InventoryController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping("/pharmacy/check-inventory")
    public String checkInventory(@RequestParam String medicineId) {
        return warehouseService.checkInventory(medicineId);
    }
}

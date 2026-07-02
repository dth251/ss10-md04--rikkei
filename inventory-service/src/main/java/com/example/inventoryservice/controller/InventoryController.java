package com.example.inventoryservice.controller;

import com.example.inventoryservice.entity.Medicine;
import com.example.inventoryservice.repository.MedicineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InventoryController {

    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);

    private final MedicineRepository medicineRepository;

    public InventoryController(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @GetMapping("/warehouse/check")
    public ResponseEntity<?> checkInventory(@RequestParam String id) {
        log.info("Checking inventory for medicine ID: {}", id);
        return medicineRepository.findById(id)
                .map(medicine -> ResponseEntity.ok("Central Warehouse: Medicine " + medicine.getName() + " is IN STOCK (Quantity: " + medicine.getStock() + ")"))
                .orElse(ResponseEntity.notFound().build());
    }
}

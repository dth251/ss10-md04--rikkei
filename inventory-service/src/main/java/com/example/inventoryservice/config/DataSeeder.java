package com.example.inventoryservice.config;

import com.example.inventoryservice.entity.Medicine;
import com.example.inventoryservice.repository.MedicineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final MedicineRepository medicineRepository;

    public DataSeeder(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Seeding initial medicine inventory data...");
        Medicine med1 = new Medicine("med-001", "Paracetamol", 100);
        Medicine med2 = new Medicine("med-002", "Panadol", 150);
        Medicine med3 = new Medicine("med-003", "Aspirin", 200);

        medicineRepository.saveAll(Arrays.asList(med1, med2, med3));
        log.info("Database seeded successfully with {} medicines.", medicineRepository.count());
    }
}

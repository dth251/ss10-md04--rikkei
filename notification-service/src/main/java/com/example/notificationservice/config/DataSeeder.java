package com.example.notificationservice.config;

import com.example.notificationservice.entity.MedicineInfo;
import com.example.notificationservice.repository.MedicineInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final MedicineInfoRepository medicineInfoRepository;

    public DataSeeder(MedicineInfoRepository medicineInfoRepository) {
        this.medicineInfoRepository = medicineInfoRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Seeding initial medicine info data for notification-service...");
        
        MedicineInfo med1 = new MedicineInfo("med-001", "Dành cho giảm đau, hạ sốt", "Paracetamol", 15000, 100);
        MedicineInfo med2 = new MedicineInfo("med-002", "Dành cho cảm cúm, đau đầu", "Panadol", 20000, 150);
        MedicineInfo med3 = new MedicineInfo("med-003", "Dành cho kháng viêm, giảm đau", "Aspirin", 25000, 200);
        MedicineInfo medKey1 = new MedicineInfo("1", "Mô tả thuốc với ID là 1", "Thuốc Mẫu 1", 30000, 50);

        medicineInfoRepository.saveAll(Arrays.asList(med1, med2, med3, medKey1));
        log.info("Database seeded successfully with {} medicine infos.", medicineInfoRepository.count());
    }
}

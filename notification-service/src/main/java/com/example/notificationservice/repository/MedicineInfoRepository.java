package com.example.notificationservice.repository;

import com.example.notificationservice.entity.MedicineInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicineInfoRepository extends JpaRepository<MedicineInfo, String> {
}

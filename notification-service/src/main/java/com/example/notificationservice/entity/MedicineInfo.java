package com.example.notificationservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "medicinse")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicineInfo {

    @Id
    private String id;
    
    private String description;
    
    @Column(name = "medicine_name")
    private String medicineName;
    
    private double price;
    
    private int quantity;
}

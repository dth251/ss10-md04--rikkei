package com.example.pharmacyservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/pharmacy")
public class PharmacyController {

    @Value("${app.branch-name:Default Branch}")
    private String branchName;

    @Value("${app.hotline:Default Hotline}")
    private String hotline;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @GetMapping("/info")
    public Map<String, String> getPharmacyInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("branchName", branchName);
        info.put("hotline", hotline);
        info.put("databaseUrl", dbUrl);
        return info;
    }
}

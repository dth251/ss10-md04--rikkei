package com.example.pharmacyservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class PharmacyServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(PharmacyServiceApplication.class);

    @Value("${app.branch-name:Default Branch}")
    private String branchName;

    @Value("${app.hotline:Default Hotline}")
    private String hotline;

    public static void main(String[] args) {
        SpringApplication.run(PharmacyServiceApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public CommandLineRunner runner() {
        return args -> {
            log.info("=================================================");
            log.info("Pharmacy Service Started successfully!");
            log.info("Loaded Branch Name from Git: {}", branchName);
            log.info("Loaded Hotline from Git: {}", hotline);
            log.info("=================================================");
        };
    }
}

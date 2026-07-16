package com.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LabUtilizationApplication {
    public static void main(String[] args) {
        SpringApplication.run(LabUtilizationApplication.class, args);
    }
}

package com.techzone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TechZoneApplication {
    public static void main(String[] args) {
        SpringApplication.run(TechZoneApplication.class, args);
        try {
            Runtime.getRuntime().exec("cmd /c start http://localhost:8088");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

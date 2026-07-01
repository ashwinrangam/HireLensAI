package com.hirelens.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.hirelens")
public class HireLensApplication {

    public static void main(String[] args) {
        SpringApplication.run(HireLensApplication.class, args);
    }
}

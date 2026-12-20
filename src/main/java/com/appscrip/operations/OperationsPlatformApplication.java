package com.appscrip.operations;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.CrossOrigin;

@SpringBootApplication
@EnableScheduling
@CrossOrigin(origins = "http://localhost:5173")
public class OperationsPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(OperationsPlatformApplication.class, args);
    }
}
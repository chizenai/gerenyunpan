package com.cloudpan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CloudPanApplication {
    public static void main(String[] args) {
        SpringApplication.run(CloudPanApplication.class, args);
    }
}
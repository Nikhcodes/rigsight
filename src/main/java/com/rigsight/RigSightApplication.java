package com.rigsight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RigSightApplication {
    public static void main(String[] args) {
        SpringApplication.run(RigSightApplication.class, args);
    }
}

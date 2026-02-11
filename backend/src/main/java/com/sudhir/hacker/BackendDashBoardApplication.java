package com.sudhir.hacker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class BackendDashBoardApplication{

    public static void main(String[] args) {
        SpringApplication.run(BackendDashBoardApplication.class, args);
    }
}

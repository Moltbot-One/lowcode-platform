package com.elcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
public class ElcpApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElcpApplication.class, args);
    }
}

package com.example.bfhjava;

import com.example.bfhjava.service.WorkflowRunner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BfhJavaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BfhJavaApplication.class, args);
    }

    @Bean
    CommandLineRunner run(WorkflowRunner runner) {
        return args -> runner.execute();
    }
}
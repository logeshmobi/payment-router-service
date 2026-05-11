package com.gomobi.router;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for the Router service.
 * This is the entry point for the Spring Boot application.
 */
@SpringBootApplication
public class RouterApplication {

    /**
     * The main method that starts the Spring Boot application.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(RouterApplication.class, args);
    }

}

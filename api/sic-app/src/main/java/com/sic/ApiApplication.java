package com.sic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot entry point for the Spanish Inquisition CMS backend API.
 *
 * @brief Main application bootstrap class scanning com.sic modules.
 */
@SpringBootApplication
public class ApiApplication {

    /**
     * Launches the embedded Tomcat server and Spring application context.
     *
     * @brief Application entry point.
     * @param args Command-line arguments passed to Spring Boot.
     */
    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }

}

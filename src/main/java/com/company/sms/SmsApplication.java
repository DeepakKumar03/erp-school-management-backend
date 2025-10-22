package com.company.sms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main entry point for the School Management System application.
 *
 * @SpringBootApplication: Combines @Configuration, @EnableAutoConfiguration,
 *                         and @ComponentScan
 * @EnableJpaAuditing: Enables JPA auditing for automatic createdAt/updatedAt
 *                     timestamps
 */
@SpringBootApplication
@EnableJpaAuditing
public class SmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmsApplication.class, args);
    }
}

package com.smartcampus.lostfound;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Entry point of the Spring Boot backend.
 * We exclude UserDetailsServiceAutoConfiguration because we use our own JWT login,
 * so Spring does not need to generate a default in-memory user/password.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class LostFoundApplication {

    public static void main(String[] args) {
        SpringApplication.run(LostFoundApplication.class, args);
    }
}

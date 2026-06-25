package com.enterprise.auth.auth_server.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordGenerator {
	@Bean
	CommandLineRunner generatePassword(PasswordEncoder passwordEncoder) {
		return args -> {
			System.out.println("PASSWORD HASH:");
			System.out.println(passwordEncoder.encode("admin123"));
		};
	}

}

package com.enterprise.auth.auth_server;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Base64;

public class TestRunner implements CommandLineRunner {
	private final PasswordEncoder passwordEncoder;

	public TestRunner(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		String encoded = passwordEncoder.encode("admin123");
		System.out.println("Encoded password: " + encoded);
		
	}
	
}

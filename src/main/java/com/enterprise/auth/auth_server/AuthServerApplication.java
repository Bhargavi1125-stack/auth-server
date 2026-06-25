package com.enterprise.auth.auth_server;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.enterprise.auth.auth_server.entity.User;
import com.enterprise.auth.auth_server.repository.UserRepository;

@SpringBootApplication
public class AuthServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthServerApplication.class, args);
	}
	@Bean
	CommandLineRunner init(UserRepository repo, PasswordEncoder encoder) {
	    return args -> {

	        if (repo.findByUsername("admin").isEmpty()) {

	            User user = new User();
	            user.setUsername("admin");
	            user.setPassword(encoder.encode("admin123"));
	            user.setTenantId(1L);
	            user.setEnabled(true);

	            repo.save(user);
	        }
	    };
	}

}

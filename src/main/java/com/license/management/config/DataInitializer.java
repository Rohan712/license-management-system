package com.license.management.config;

import com.license.management.entity.User;
import com.license.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	// Default admin credentials
	private static final String DEFAULT_ADMIN_EMAIL = "admin@license.com";
	private static final String DEFAULT_ADMIN_PASSWORD = "Admin@123";

	@Override
	public void run(String... args) {
		initializeAdminUser();
	}

	private void initializeAdminUser() {
		// Check if admin user already exists
		if (userRepository.findByEmailIgnoreCase(DEFAULT_ADMIN_EMAIL).isEmpty()) {
			User adminUser = User.builder()
					.email(DEFAULT_ADMIN_EMAIL)
					.passwordHash(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD))
					.role(User.UserRole.ADMIN)
					.build();

			userRepository.save(adminUser);
			log.info("==========================================");
			log.info("Admin account created successfully!");
			log.info("Email: {}", DEFAULT_ADMIN_EMAIL);
			log.info("Password: {}", DEFAULT_ADMIN_PASSWORD);
			log.info("==========================================");
		} else {
			log.info("Admin user already exists with email: {}", DEFAULT_ADMIN_EMAIL);
		}
	}
}








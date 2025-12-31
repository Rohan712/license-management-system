package com.license.management.service;

import com.license.management.dto.request.AdminLoginRequest;
import com.license.management.dto.request.CustomerLoginRequest;
import com.license.management.dto.request.CustomerSignupRequest;
import com.license.management.dto.response.LoginResponse;
import com.license.management.dto.response.SDKAuthResponse;
import com.license.management.entity.*;
import com.license.management.exception.BadRequestException;
import com.license.management.exception.UnauthorizedException;
import com.license.management.repository.*;
import com.license.management.util.ApiKeyUtil;
import com.license.management.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final CustomerRepository customerRepository;
	private final ApiKeyRepository apiKeyRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final ApiKeyUtil apiKeyUtil;

	@Override
	public LoginResponse adminLogin(AdminLoginRequest request) {
		User user = userRepository.findByEmailIgnoreCase(request.getEmail())
				.orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

		if (user.getRole() != User.UserRole.ADMIN) {
			throw new UnauthorizedException("Invalid credentials");
		}

		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			throw new UnauthorizedException("Invalid credentials");
		}

		String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
		return LoginResponse.builder()
				.token(token)
				.email(user.getEmail())
				.expiresIn((int) jwtUtil.getJwtExpiration())
				.build();
	}

	@Override
	public LoginResponse customerLogin(CustomerLoginRequest request) {
		User user = userRepository.findByEmailIgnoreCase(request.getEmail())
				.orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

		if (user.getRole() != User.UserRole.CUSTOMER) {
			throw new UnauthorizedException("Invalid credentials");
		}

		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			throw new UnauthorizedException("Invalid credentials");
		}

		Customer customer = customerRepository.findByUser(user)
				.orElseThrow(() -> new BadRequestException("Customer profile not found"));

		String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
		return LoginResponse.builder()
				.token(token)
				.email(user.getEmail())
				.name(customer.getName())
				.phone(customer.getPhone())
				.expiresIn((int) jwtUtil.getJwtExpiration())
				.build();
	}

	@Override
	@Transactional
	public LoginResponse customerSignup(CustomerSignupRequest request) {
		if (userRepository.findByEmailIgnoreCase(request.getEmail()).isPresent()) {
			throw new BadRequestException("Email already exists");
		}

		User user = User.builder()
				.email(request.getEmail())
				.passwordHash(passwordEncoder.encode(request.getPassword()))
				.role(User.UserRole.CUSTOMER)
				.build();
		user = userRepository.save(user);

		Customer customer = Customer.builder()
				.user(user)
				.name(request.getName())
				.phone(request.getPhone())
				.build();
		customer = customerRepository.save(customer);

		String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
		return LoginResponse.builder()
				.token(token)
				.email(user.getEmail())
				.name(customer.getName())
				.phone(customer.getPhone())
				.expiresIn((int) jwtUtil.getJwtExpiration())
				.build();
	}

	@Override
	@Transactional
	public SDKAuthResponse sdkLogin(CustomerLoginRequest request) {
		User user = userRepository.findByEmailIgnoreCase(request.getEmail())
				.orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

		if (user.getRole() != User.UserRole.CUSTOMER) {
			throw new UnauthorizedException("Invalid credentials");
		}

		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			throw new UnauthorizedException("Invalid credentials");
		}

		Customer customer = customerRepository.findByUser(user)
				.orElseThrow(() -> new BadRequestException("Customer profile not found"));

		// Get or create API key
		ApiKey apiKey = apiKeyRepository.findByCustomer(customer)
				.orElseGet(() -> {
					ApiKey newApiKey = ApiKey.builder()
							.customer(customer)
							.apiKey(apiKeyUtil.generateApiKey())
							.build();
					return apiKeyRepository.save(newApiKey);
				});

		String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
		return SDKAuthResponse.builder()
				.apiKey(apiKey.getApiKey())
				.token(token)
				.name(customer.getName())
				.phone(customer.getPhone())
				.expiresIn((int) jwtUtil.getJwtExpiration())
				.build();
	}

	@Override
	@Transactional
	public SDKAuthResponse sdkSignup(CustomerSignupRequest request) {
		if (userRepository.findByEmailIgnoreCase(request.getEmail()).isPresent()) {
			throw new BadRequestException("Email already exists");
		}

		// Create user
		User user = User.builder()
				.email(request.getEmail())
				.passwordHash(passwordEncoder.encode(request.getPassword()))
				.role(User.UserRole.CUSTOMER)
				.build();
		user = userRepository.save(user);

		// Create customer profile
		Customer customer = Customer.builder()
				.user(user)
				.name(request.getName())
				.phone(request.getPhone())
				.build();
		customer = customerRepository.save(customer);

		// Generate API key
		ApiKey apiKey = ApiKey.builder()
				.customer(customer)
				.apiKey(apiKeyUtil.generateApiKey())
				.build();
		apiKey = apiKeyRepository.save(apiKey);

		// Generate JWT token
		String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
		
		return SDKAuthResponse.builder()
				.apiKey(apiKey.getApiKey())
				.token(token)
				.name(customer.getName())
				.phone(customer.getPhone())
				.expiresIn((int) jwtUtil.getJwtExpiration())
				.build();
	}
}


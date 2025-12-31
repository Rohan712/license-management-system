package com.license.management.controller;

import com.license.management.dto.request.AdminLoginRequest;
import com.license.management.dto.request.CustomerLoginRequest;
import com.license.management.dto.request.CustomerSignupRequest;
import com.license.management.dto.response.ApiResponse;
import com.license.management.dto.response.LoginResponse;
import com.license.management.dto.response.SDKAuthResponse;
import com.license.management.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
@Slf4j
public class AuthController {

	private final AuthService authService;

	@PostMapping("/api/admin/login")
	public ResponseEntity<ApiResponse<LoginResponse>> adminLogin(@Valid @RequestBody AdminLoginRequest request) {
		LoginResponse response = authService.adminLogin(request);
		return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
				.success(true)
				.data(response)
				.build());
	}

	@PostMapping("/api/customer/login")
	public ResponseEntity<ApiResponse<LoginResponse>> customerLogin(@Valid @RequestBody CustomerLoginRequest request) {
		LoginResponse response = authService.customerLogin(request);
		return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
				.success(true)
				.data(response)
				.build());
	}

	@PostMapping("/api/customer/signup")
	public ResponseEntity<ApiResponse<LoginResponse>> customerSignup(@Valid @RequestBody CustomerSignupRequest request) {
		LoginResponse response = authService.customerSignup(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.<LoginResponse>builder()
						.success(true)
						.data(response)
						.message("Account created successfully")
						.build());
	}

	@PostMapping("/sdk/auth/login")
	public ResponseEntity<ApiResponse<SDKAuthResponse>> sdkLogin(@Valid @RequestBody CustomerLoginRequest request) {
		SDKAuthResponse response = authService.sdkLogin(request);
		return ResponseEntity.ok(ApiResponse.<SDKAuthResponse>builder()
				.success(true)
				.data(response)
				.build());
	}

	@PostMapping("/sdk/auth/signup")
	public ResponseEntity<ApiResponse<SDKAuthResponse>> sdkSignup(@Valid @RequestBody CustomerSignupRequest request) {
		SDKAuthResponse response = authService.sdkSignup(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.<SDKAuthResponse>builder()
						.success(true)
						.data(response)
						.message("SDK account created successfully")
						.build());
	}
}


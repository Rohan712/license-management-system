package com.license.management.controller;

import com.license.management.dto.request.SubscriptionRequest;
import com.license.management.dto.response.ApiResponse;
import com.license.management.dto.response.CustomerSubscriptionResponse;
import com.license.management.dto.response.PaginationInfo;
import com.license.management.dto.response.SubscriptionDto;
import com.license.management.entity.Customer;
import com.license.management.entity.User;
import com.license.management.repository.CustomerRepository;
import com.license.management.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

	private final SubscriptionService subscriptionService;
	private final CustomerRepository customerRepository;

	@GetMapping("/subscription")
	public ResponseEntity<ApiResponse<CustomerSubscriptionResponse>> getCurrentSubscription(
			@AuthenticationPrincipal User user) {
		Customer customer = customerRepository.findByUser(user)
				.orElseThrow(() -> new RuntimeException("Customer profile not found"));
		CustomerSubscriptionResponse response = subscriptionService.getCurrentSubscription(customer);
		return ResponseEntity.ok(ApiResponse.<CustomerSubscriptionResponse>builder()
				.success(true)
				.data(response)
				.build());
	}

	@PostMapping("/subscription")
	public ResponseEntity<ApiResponse<Map<String, Object>>> requestSubscription(
			@AuthenticationPrincipal User user,
			@Valid @RequestBody SubscriptionRequest request) {
		Customer customer = customerRepository.findByUser(user)
				.orElseThrow(() -> new RuntimeException("Customer profile not found"));
		SubscriptionDto subscription = subscriptionService.requestSubscription(customer, request);
		
		Map<String, Object> responseData = new HashMap<>();
		responseData.put("id", subscription.getId());
		responseData.put("status", subscription.getStatus());
		responseData.put("requestedAt", subscription.getRequestedAt());
		
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.<Map<String, Object>>builder()
						.success(true)
						.data(responseData)
						.message("Subscription request submitted successfully")
						.build());
	}

	@DeleteMapping("/subscription")
	public ResponseEntity<ApiResponse<Map<String, Object>>> deactivateSubscription(
			@AuthenticationPrincipal User user) {
		Customer customer = customerRepository.findByUser(user)
				.orElseThrow(() -> new RuntimeException("Customer profile not found"));
		subscriptionService.deactivateSubscription(customer);
		
		Map<String, Object> responseData = new HashMap<>();
		responseData.put("deactivatedAt", OffsetDateTime.now());
		
		return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
				.success(true)
				.data(responseData)
				.message("Subscription deactivated successfully")
				.build());
	}

	@GetMapping("/subscription-history")
	public ResponseEntity<ApiResponse<Page<SubscriptionDto>>> getSubscriptionHistory(
			@AuthenticationPrincipal User user,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int limit,
			@RequestParam(defaultValue = "desc") String sort) {
		Customer customer = customerRepository.findByUser(user)
				.orElseThrow(() -> new RuntimeException("Customer profile not found"));
		Pageable pageable = PageRequest.of(page, limit);
		Page<SubscriptionDto> history = subscriptionService.getSubscriptionHistory(customer, pageable, sort);
		
		return ResponseEntity.ok(ApiResponse.<Page<SubscriptionDto>>builder()
				.success(true)
				.data(history)
				.pagination(PaginationInfo.builder()
						.page(page)
						.limit(limit)
						.total(history.getTotalElements())
						.build())
				.build());
	}
}


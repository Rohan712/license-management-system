package com.license.management.controller;

import com.license.management.dto.request.SubscriptionRequest;
import com.license.management.dto.response.ApiResponse;
import com.license.management.dto.response.CustomerSubscriptionResponse;
import com.license.management.dto.response.PaginationInfo;
import com.license.management.dto.response.SubscriptionDto;
import com.license.management.entity.Customer;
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
@RequestMapping("/sdk/v1")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('CUSTOMER')")
public class SDKController {

	private final SubscriptionService subscriptionService;
	private final CustomerRepository customerRepository;

	@GetMapping("/subscription")
	public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentSubscription(
			@AuthenticationPrincipal Customer customer) {
		CustomerSubscriptionResponse response = subscriptionService.getCurrentSubscription(customer);
		
		Map<String, Object> subscriptionData = new HashMap<>();
		subscriptionData.put("id", response.getId());
		subscriptionData.put("pack_name", response.getPack().getName());
		subscriptionData.put("pack_sku", response.getPack().getSku());
		subscriptionData.put("price", response.getPack().getPrice());
		subscriptionData.put("status", response.getStatus());
		subscriptionData.put("assigned_at", response.getAssignedAt());
		subscriptionData.put("expires_at", response.getExpiresAt());
		subscriptionData.put("is_valid", response.getIsValid());
		
		return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
				.success(true)
				.data(subscriptionData)
				.build());
	}

	@PostMapping("/subscription")
	public ResponseEntity<ApiResponse<Map<String, Object>>> requestSubscription(
			@AuthenticationPrincipal Customer customer,
			@Valid @RequestBody Map<String, String> request) {
		// SDK uses pack_sku instead of sku
		String sku = request.get("pack_sku");
		if (sku == null) {
			sku = request.get("sku");
		}
		SubscriptionRequest sdkRequest = new SubscriptionRequest();
		sdkRequest.setSku(sku);
		
		SubscriptionDto subscription = subscriptionService.requestSubscription(customer, sdkRequest);
		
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
			@AuthenticationPrincipal Customer customer) {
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
			@AuthenticationPrincipal Customer customer,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int limit,
			@RequestParam(defaultValue = "desc") String sort) {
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


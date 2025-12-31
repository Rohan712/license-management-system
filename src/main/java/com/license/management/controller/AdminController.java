package com.license.management.controller;

import com.license.management.dto.request.AssignSubscriptionRequest;
import com.license.management.dto.request.CustomerCreateRequest;
import com.license.management.dto.request.CustomerUpdateRequest;
import com.license.management.dto.request.SubscriptionPackCreateRequest;
import com.license.management.dto.request.SubscriptionPackUpdateRequest;
import com.license.management.dto.response.*;
import com.license.management.entity.User;
import com.license.management.service.AdminService;
import com.license.management.service.CustomerService;
import com.license.management.service.SubscriptionPackService;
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

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

	private final AdminService adminService;
	private final CustomerService customerService;
	private final SubscriptionPackService packService;
	private final SubscriptionService subscriptionService;

	@GetMapping("/dashboard")
	public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(@AuthenticationPrincipal User user) {
		DashboardResponse response = adminService.getDashboard();
		return ResponseEntity.ok(ApiResponse.<DashboardResponse>builder()
				.success(true)
				.data(response)
				.build());
	}

	@GetMapping("/customers")
	public ResponseEntity<ApiResponse<Page<CustomerDto>>> getCustomers(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int limit,
			@RequestParam(required = false) String search) {
		Pageable pageable = PageRequest.of(page, limit);
		Page<CustomerDto> customers = customerService.getAllCustomers(pageable, search);
		return ResponseEntity.ok(ApiResponse.<Page<CustomerDto>>builder()
				.success(true)
				.data(customers)
				.pagination(PaginationInfo.builder()
						.page(page)
						.limit(limit)
						.total(customers.getTotalElements())
						.build())
				.build());
	}

	@PostMapping("/customers")
	public ResponseEntity<ApiResponse<CustomerDto>> createCustomer(@Valid @RequestBody CustomerCreateRequest request) {
		CustomerDto customer = customerService.createCustomer(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.<CustomerDto>builder()
						.success(true)
						.data(customer)
						.build());
	}

	@GetMapping("/customers/{customerId}")
	public ResponseEntity<ApiResponse<CustomerDto>> getCustomer(@PathVariable Long customerId) {
		CustomerDto customer = customerService.getCustomerById(customerId);
		return ResponseEntity.ok(ApiResponse.<CustomerDto>builder()
				.success(true)
				.data(customer)
				.build());
	}

	@PutMapping("/customers/{customerId}")
	public ResponseEntity<ApiResponse<CustomerDto>> updateCustomer(
			@PathVariable Long customerId,
			@Valid @RequestBody CustomerUpdateRequest request) {
		CustomerDto customer = customerService.updateCustomer(customerId, request);
		return ResponseEntity.ok(ApiResponse.<CustomerDto>builder()
				.success(true)
				.data(customer)
				.build());
	}

	@DeleteMapping("/customers/{customerId}")
	public ResponseEntity<ApiResponse<Object>> deleteCustomer(@PathVariable Long customerId) {
		customerService.deleteCustomer(customerId);
		return ResponseEntity.ok(ApiResponse.builder()
				.success(true)
				.message("Customer deleted successfully")
				.build());
	}

	@GetMapping("/subscription-packs")
	public ResponseEntity<ApiResponse<Page<SubscriptionPackDto>>> getPacks(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int limit) {
		Pageable pageable = PageRequest.of(page, limit);
		Page<SubscriptionPackDto> packs = packService.getAllPacks(pageable);
		return ResponseEntity.ok(ApiResponse.<Page<SubscriptionPackDto>>builder()
				.success(true)
				.data(packs)
				.pagination(PaginationInfo.builder()
						.page(page)
						.limit(limit)
						.total(packs.getTotalElements())
						.build())
				.build());
	}

	@PostMapping("/subscription-packs")
	public ResponseEntity<ApiResponse<SubscriptionPackDto>> createPack(
			@Valid @RequestBody SubscriptionPackCreateRequest request) {
		SubscriptionPackDto pack = packService.createPack(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.<SubscriptionPackDto>builder()
						.success(true)
						.data(pack)
						.build());
	}

	@PutMapping("/subscription-packs/{packId}")
	public ResponseEntity<ApiResponse<SubscriptionPackDto>> updatePack(
			@PathVariable Long packId,
			@Valid @RequestBody SubscriptionPackUpdateRequest request) {
		SubscriptionPackDto pack = packService.updatePack(packId, request);
		return ResponseEntity.ok(ApiResponse.<SubscriptionPackDto>builder()
				.success(true)
				.data(pack)
				.build());
	}

	@DeleteMapping("/subscription-packs/{packId}")
	public ResponseEntity<ApiResponse<Object>> deletePack(@PathVariable Long packId) {
		packService.deletePack(packId);
		return ResponseEntity.ok(ApiResponse.builder()
				.success(true)
				.message("Subscription pack deleted successfully")
				.build());
	}

	@GetMapping("/subscriptions")
	public ResponseEntity<ApiResponse<Page<SubscriptionDto>>> getSubscriptions(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int limit,
			@RequestParam(required = false) String status) {
		Pageable pageable = PageRequest.of(page, limit);
		Page<SubscriptionDto> subscriptions = subscriptionService.getAllSubscriptions(pageable, status);
		return ResponseEntity.ok(ApiResponse.<Page<SubscriptionDto>>builder()
				.success(true)
				.data(subscriptions)
				.pagination(PaginationInfo.builder()
						.page(page)
						.limit(limit)
						.total(subscriptions.getTotalElements())
						.build())
				.build());
	}

	@PostMapping("/subscriptions/{subscriptionId}/approve")
	public ResponseEntity<ApiResponse<Object>> approveSubscription(@PathVariable Long subscriptionId) {
		subscriptionService.approveSubscription(subscriptionId);
		return ResponseEntity.ok(ApiResponse.builder()
				.success(true)
				.message("Subscription approved successfully")
				.build());
	}

	@PostMapping("/customers/{customerId}/assign-subscription")
	public ResponseEntity<ApiResponse<Object>> assignSubscription(
			@PathVariable Long customerId,
			@Valid @RequestBody AssignSubscriptionRequest request) {
		com.license.management.entity.Customer customer = customerService.getCustomerEntityById(customerId);
		subscriptionService.assignSubscription(customer, request);
		return ResponseEntity.ok(ApiResponse.builder()
				.success(true)
				.message("Subscription assigned successfully")
				.build());
	}

	@DeleteMapping("/customers/{customerId}/subscription/{subscriptionId}")
	public ResponseEntity<ApiResponse<Object>> unassignSubscription(
			@PathVariable Long customerId,
			@PathVariable Long subscriptionId) {
		subscriptionService.unassignSubscription(customerId, subscriptionId);
		return ResponseEntity.ok(ApiResponse.builder()
				.success(true)
				.message("Subscription unassigned successfully")
				.build());
	}
}


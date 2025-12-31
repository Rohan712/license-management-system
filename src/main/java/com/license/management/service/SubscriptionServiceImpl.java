package com.license.management.service;

import com.license.management.dto.request.AssignSubscriptionRequest;
import com.license.management.dto.request.SubscriptionRequest;
import com.license.management.dto.response.CustomerSubscriptionResponse;
import com.license.management.dto.response.SubscriptionDto;
import com.license.management.entity.*;
import com.license.management.exception.BadRequestException;
import com.license.management.exception.ResourceNotFoundException;
import com.license.management.repository.SubscriptionPackRepository;
import com.license.management.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionServiceImpl implements SubscriptionService {

	private final SubscriptionRepository subscriptionRepository;
	private final SubscriptionPackRepository packRepository;

	@Override
	@Transactional
	public SubscriptionDto requestSubscription(Customer customer, SubscriptionRequest request) {
		// Check if customer has active subscription
		subscriptionRepository.findByCustomerAndStatus(customer, Subscription.SubscriptionStatus.ACTIVE)
				.ifPresent(s -> {
					throw new BadRequestException("Customer already has an active subscription");
				});

		SubscriptionPack pack = packRepository.findBySku(request.getSku())
				.orElseThrow(() -> new ResourceNotFoundException("Subscription pack not found"));

		Subscription subscription = Subscription.builder()
				.customer(customer)
				.pack(pack)
				.status(Subscription.SubscriptionStatus.REQUESTED)
				.requestedAt(OffsetDateTime.now())
				.build();

		subscription = subscriptionRepository.save(subscription);
		return toDto(subscription);
	}

	@Override
	public CustomerSubscriptionResponse getCurrentSubscription(Customer customer) {
		Subscription subscription = subscriptionRepository
				.findByCustomerAndStatus(customer, Subscription.SubscriptionStatus.ACTIVE)
				.orElseThrow(() -> new ResourceNotFoundException("No active subscription found"));

		boolean isValid = subscription.getExpiresAt() != null &&
				subscription.getExpiresAt().isAfter(OffsetDateTime.now());

		CustomerSubscriptionResponse.PackInfo packInfo = CustomerSubscriptionResponse.PackInfo.builder()
				.name(subscription.getPack().getName())
				.sku(subscription.getPack().getSku())
				.price(subscription.getPack().getPrice())
				.validityMonths(subscription.getPack().getValidityMonths())
				.build();

		return CustomerSubscriptionResponse.builder()
				.id(subscription.getId())
				.pack(packInfo)
				.status(subscription.getStatus().name())
				.assignedAt(subscription.getAssignedAt())
				.expiresAt(subscription.getExpiresAt())
				.isValid(isValid)
				.build();
	}

	@Override
	@Transactional
	public void deactivateSubscription(Customer customer) {
		Subscription subscription = subscriptionRepository
				.findByCustomerAndStatus(customer, Subscription.SubscriptionStatus.ACTIVE)
				.orElseThrow(() -> new ResourceNotFoundException("No active subscription found"));

		subscription.setStatus(Subscription.SubscriptionStatus.INACTIVE);
		subscription.setDeactivatedAt(OffsetDateTime.now());
		subscriptionRepository.save(subscription);
	}

	@Override
	public Page<SubscriptionDto> getSubscriptionHistory(Customer customer, Pageable pageable, String sort) {
		Sort sortOrder = "asc".equalsIgnoreCase(sort) ?
				Sort.by(Sort.Direction.ASC, "createdAt") :
				Sort.by(Sort.Direction.DESC, "createdAt");
		Pageable sortedPageable = org.springframework.data.domain.PageRequest.of(
				pageable.getPageNumber(),
				pageable.getPageSize(),
				sortOrder
		);
		return subscriptionRepository.findByCustomerOrderByCreatedAtDesc(customer, sortedPageable)
				.map(this::toDto);
	}

	@Override
	@Transactional
	public SubscriptionDto approveSubscription(Long subscriptionId) {
		Subscription subscription = subscriptionRepository.findById(subscriptionId)
				.orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

		if (subscription.getStatus() != Subscription.SubscriptionStatus.REQUESTED) {
			throw new BadRequestException("Only requested subscriptions can be approved");
		}

		subscription.setStatus(Subscription.SubscriptionStatus.APPROVED);
		subscription.setApprovedAt(OffsetDateTime.now());
		subscription = subscriptionRepository.save(subscription);
		return toDto(subscription);
	}

	@Override
	@Transactional
	public SubscriptionDto assignSubscription(Customer customer, AssignSubscriptionRequest request) {
		// Check if customer has active subscription
		subscriptionRepository.findByCustomerAndStatus(customer, Subscription.SubscriptionStatus.ACTIVE)
				.ifPresent(s -> {
					throw new BadRequestException("Customer already has an active subscription");
				});

		SubscriptionPack pack = packRepository.findById(request.getPackId())
				.orElseThrow(() -> new ResourceNotFoundException("Subscription pack not found"));

		Subscription subscription = Subscription.builder()
				.customer(customer)
				.pack(pack)
				.status(Subscription.SubscriptionStatus.ACTIVE)
				.assignedAt(OffsetDateTime.now())
				.expiresAt(OffsetDateTime.now().plusMonths(pack.getValidityMonths()))
				.build();

		subscription = subscriptionRepository.save(subscription);
		return toDto(subscription);
	}

	@Override
	@Transactional
	public void unassignSubscription(Long customerId, Long subscriptionId) {
		Subscription subscription = subscriptionRepository.findById(subscriptionId)
				.orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

		if (!subscription.getCustomer().getId().equals(customerId)) {
			throw new BadRequestException("Subscription does not belong to this customer");
		}

		if (subscription.getStatus() == Subscription.SubscriptionStatus.ACTIVE) {
			subscription.setStatus(Subscription.SubscriptionStatus.INACTIVE);
			subscription.setDeactivatedAt(OffsetDateTime.now());
			subscriptionRepository.save(subscription);
		}
	}

	@Override
	public Page<SubscriptionDto> getAllSubscriptions(Pageable pageable, String status) {
		Subscription.SubscriptionStatus statusEnum = status != null ?
				Subscription.SubscriptionStatus.valueOf(status.toUpperCase()) : null;
		return subscriptionRepository.findAllWithStatusFilter(statusEnum, pageable)
				.map(this::toDto);
	}

	private SubscriptionDto toDto(Subscription subscription) {
		return SubscriptionDto.builder()
				.id(subscription.getId())
				.customerId(subscription.getCustomer().getId())
				.packId(subscription.getPack().getId())
				.status(subscription.getStatus().name())
				.packName(subscription.getPack().getName())
				.packSku(subscription.getPack().getSku())
				.price(subscription.getPack().getPrice())
				.validityMonths(subscription.getPack().getValidityMonths())
				.requestedAt(subscription.getRequestedAt())
				.approvedAt(subscription.getApprovedAt())
				.assignedAt(subscription.getAssignedAt())
				.expiresAt(subscription.getExpiresAt())
				.deactivatedAt(subscription.getDeactivatedAt())
				.createdAt(subscription.getCreatedAt())
				.updatedAt(subscription.getUpdatedAt())
				.build();
	}
}


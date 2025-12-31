package com.license.management.service;

import com.license.management.dto.request.AssignSubscriptionRequest;
import com.license.management.dto.request.SubscriptionRequest;
import com.license.management.dto.response.CustomerSubscriptionResponse;
import com.license.management.dto.response.SubscriptionDto;
import com.license.management.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SubscriptionService {
	SubscriptionDto requestSubscription(Customer customer, SubscriptionRequest request);
	CustomerSubscriptionResponse getCurrentSubscription(Customer customer);
	void deactivateSubscription(Customer customer);
	Page<SubscriptionDto> getSubscriptionHistory(Customer customer, Pageable pageable, String sort);
	SubscriptionDto approveSubscription(Long subscriptionId);
	SubscriptionDto assignSubscription(Customer customer, AssignSubscriptionRequest request);
	void unassignSubscription(Long customerId, Long subscriptionId);
	Page<SubscriptionDto> getAllSubscriptions(Pageable pageable, String status);
}


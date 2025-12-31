package com.license.management.service;

import com.license.management.dto.response.DashboardResponse;
import com.license.management.entity.Subscription;
import com.license.management.repository.CustomerRepository;
import com.license.management.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminServiceImpl implements AdminService {

	private final CustomerRepository customerRepository;
	private final SubscriptionRepository subscriptionRepository;

	@Override
	public DashboardResponse getDashboard() {
		long totalCustomers = customerRepository.count();
		long activeSubscriptions = subscriptionRepository
				.findAllWithStatusFilter(Subscription.SubscriptionStatus.ACTIVE, null)
				.getTotalElements();
		long pendingRequests = subscriptionRepository
				.findAllWithStatusFilter(Subscription.SubscriptionStatus.REQUESTED, null)
				.getTotalElements();

		// Calculate total revenue (simplified - sum of all active subscription prices)
		BigDecimal totalRevenue = subscriptionRepository
				.findAllWithStatusFilter(Subscription.SubscriptionStatus.ACTIVE, null)
				.getContent()
				.stream()
				.map(s -> s.getPack().getPrice())
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		// Recent activities (simplified)
		List<DashboardResponse.RecentActivity> recentActivities = new ArrayList<>();

		return DashboardResponse.builder()
				.totalCustomers(totalCustomers)
				.activeSubscriptions(activeSubscriptions)
				.pendingRequests(pendingRequests)
				.totalRevenue(totalRevenue)
				.recentActivities(recentActivities)
				.build();
	}
}


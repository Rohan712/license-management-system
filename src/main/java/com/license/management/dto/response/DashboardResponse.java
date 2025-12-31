package com.license.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
	private Long totalCustomers;
	private Long activeSubscriptions;
	private Long pendingRequests;
	private BigDecimal totalRevenue;
	private List<RecentActivity> recentActivities;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class RecentActivity {
		private String type;
		private String customer;
		private String pack;
		private String timestamp;
	}
}


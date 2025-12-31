package com.license.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSubscriptionResponse {
	private Long id;
	private PackInfo pack;
	private String status;
	private OffsetDateTime assignedAt;
	private OffsetDateTime expiresAt;
	private Boolean isValid;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class PackInfo {
		private String name;
		private String sku;
		private BigDecimal price;
		private Integer validityMonths;
	}
}


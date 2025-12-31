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
public class SubscriptionDto {
	private Long id;
	private Long customerId;
	private Long packId;
	private String status;
	private String packName;
	private String packSku;
	private BigDecimal price;
	private Integer validityMonths;
	private OffsetDateTime requestedAt;
	private OffsetDateTime approvedAt;
	private OffsetDateTime assignedAt;
	private OffsetDateTime expiresAt;
	private OffsetDateTime deactivatedAt;
	private OffsetDateTime createdAt;
	private OffsetDateTime updatedAt;
}


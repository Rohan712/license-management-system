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
public class SubscriptionPackDto {
	private Long id;
	private String name;
	private String description;
	private String sku;
	private BigDecimal price;
	private Integer validityMonths;
	private OffsetDateTime createdAt;
	private OffsetDateTime updatedAt;
}


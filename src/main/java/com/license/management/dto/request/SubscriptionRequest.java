package com.license.management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubscriptionRequest {
	@NotBlank(message = "SKU is required")
	private String sku;
}


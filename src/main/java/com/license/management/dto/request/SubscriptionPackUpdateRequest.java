package com.license.management.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SubscriptionPackUpdateRequest {
	private String name;
	private String description;
	private String sku;

	@DecimalMin(value = "0.01", message = "Price must be greater than 0")
	private BigDecimal price;

	@Min(value = 1, message = "Validity months must be between 1 and 12")
	@Max(value = 12, message = "Validity months must be between 1 and 12")
	private Integer validityMonths;
}


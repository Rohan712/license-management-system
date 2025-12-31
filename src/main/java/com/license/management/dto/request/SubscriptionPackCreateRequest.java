package com.license.management.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SubscriptionPackCreateRequest {
	@NotBlank(message = "Name is required")
	private String name;

	@NotBlank(message = "Description is required")
	private String description;

	@NotBlank(message = "SKU is required")
	private String sku;

	@NotNull(message = "Price is required")
	@DecimalMin(value = "0.01", message = "Price must be greater than 0")
	private BigDecimal price;

	@NotNull(message = "Validity months is required")
	@Min(value = 1, message = "Validity months must be between 1 and 12")
	@Max(value = 12, message = "Validity months must be between 1 and 12")
	private Integer validityMonths;
}


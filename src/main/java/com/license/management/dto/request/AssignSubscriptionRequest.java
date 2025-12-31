package com.license.management.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignSubscriptionRequest {
	@NotNull(message = "Pack ID is required")
	private Long packId;
}


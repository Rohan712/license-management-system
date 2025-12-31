package com.license.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SDKAuthResponse {
	private String apiKey;
	private String token;
	private String name;
	private String phone;
	private Integer expiresIn;
}


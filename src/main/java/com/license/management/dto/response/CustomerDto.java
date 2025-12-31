package com.license.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {
	private Long id;
	private String name;
	private String email;
	private String phone;
	private OffsetDateTime createdAt;
	private OffsetDateTime updatedAt;
}


package com.license.management.service;

import com.license.management.dto.request.SubscriptionPackCreateRequest;
import com.license.management.dto.request.SubscriptionPackUpdateRequest;
import com.license.management.dto.response.SubscriptionPackDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SubscriptionPackService {
	Page<SubscriptionPackDto> getAllPacks(Pageable pageable);
	SubscriptionPackDto getPackById(Long id);
	SubscriptionPackDto createPack(SubscriptionPackCreateRequest request);
	SubscriptionPackDto updatePack(Long id, SubscriptionPackUpdateRequest request);
	void deletePack(Long id);
}


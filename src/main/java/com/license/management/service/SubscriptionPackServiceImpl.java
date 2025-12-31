package com.license.management.service;

import com.license.management.dto.request.SubscriptionPackCreateRequest;
import com.license.management.dto.request.SubscriptionPackUpdateRequest;
import com.license.management.dto.response.SubscriptionPackDto;
import com.license.management.entity.SubscriptionPack;
import com.license.management.exception.BadRequestException;
import com.license.management.exception.ResourceNotFoundException;
import com.license.management.repository.SubscriptionPackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionPackServiceImpl implements SubscriptionPackService {

	private final SubscriptionPackRepository packRepository;

	@Override
	public Page<SubscriptionPackDto> getAllPacks(Pageable pageable) {
		return packRepository.findAll(pageable)
				.map(this::toDto);
	}

	@Override
	public SubscriptionPackDto getPackById(Long id) {
		SubscriptionPack pack = packRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Subscription pack not found"));
		return toDto(pack);
	}

	@Override
	@Transactional
	public SubscriptionPackDto createPack(SubscriptionPackCreateRequest request) {
		if (packRepository.findBySku(request.getSku()).isPresent()) {
			throw new BadRequestException("SKU already exists");
		}

		SubscriptionPack pack = SubscriptionPack.builder()
				.name(request.getName())
				.description(request.getDescription())
				.sku(request.getSku())
				.price(request.getPrice())
				.validityMonths(request.getValidityMonths())
				.build();

		pack = packRepository.save(pack);
		return toDto(pack);
	}

	@Override
	@Transactional
	public SubscriptionPackDto updatePack(Long id, SubscriptionPackUpdateRequest request) {
		SubscriptionPack pack = packRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Subscription pack not found"));

		if (request.getName() != null) {
			pack.setName(request.getName());
		}
		if (request.getDescription() != null) {
			pack.setDescription(request.getDescription());
		}
		if (request.getSku() != null) {
			if (packRepository.findBySku(request.getSku())
					.filter(p -> !p.getId().equals(id))
					.isPresent()) {
				throw new BadRequestException("SKU already exists");
			}
			pack.setSku(request.getSku());
		}
		if (request.getPrice() != null) {
			pack.setPrice(request.getPrice());
		}
		if (request.getValidityMonths() != null) {
			pack.setValidityMonths(request.getValidityMonths());
		}

		pack = packRepository.save(pack);
		return toDto(pack);
	}

	@Override
	@Transactional
	public void deletePack(Long id) {
		SubscriptionPack pack = packRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Subscription pack not found"));
		packRepository.delete(pack);
	}

	private SubscriptionPackDto toDto(SubscriptionPack pack) {
		return SubscriptionPackDto.builder()
				.id(pack.getId())
				.name(pack.getName())
				.description(pack.getDescription())
				.sku(pack.getSku())
				.price(pack.getPrice())
				.validityMonths(pack.getValidityMonths())
				.createdAt(pack.getCreatedAt())
				.updatedAt(pack.getUpdatedAt())
				.build();
	}
}


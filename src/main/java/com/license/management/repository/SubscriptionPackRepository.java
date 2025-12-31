package com.license.management.repository;

import com.license.management.entity.SubscriptionPack;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubscriptionPackRepository extends JpaRepository<SubscriptionPack, Long> {
	Optional<SubscriptionPack> findBySku(String sku);
	Page<SubscriptionPack> findAll(Pageable pageable);
}


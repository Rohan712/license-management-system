package com.license.management.repository;

import com.license.management.entity.Customer;
import com.license.management.entity.Subscription;
import com.license.management.entity.Subscription.SubscriptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
	List<Subscription> findByCustomer(Customer customer);

	Optional<Subscription> findByCustomerAndStatus(Customer customer, SubscriptionStatus status);

	@Query("SELECT s FROM Subscription s WHERE s.customer = :customer ORDER BY s.createdAt DESC")
	Page<Subscription> findByCustomerOrderByCreatedAtDesc(@Param("customer") Customer customer, Pageable pageable);

	@Query("SELECT s FROM Subscription s WHERE " +
			"(:status IS NULL OR s.status = :status)")
	Page<Subscription> findAllWithStatusFilter(@Param("status") SubscriptionStatus status, Pageable pageable);
}


package com.license.management.repository;

import com.license.management.entity.Customer;
import com.license.management.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
	Optional<Customer> findByUser(User user);

	@Query("SELECT c FROM Customer c WHERE " +
			"(:search IS NULL OR :search = '' OR " +
			"LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
			"LOWER(c.user.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
			"c.phone LIKE CONCAT('%', :search, '%'))")
	Page<Customer> findAllWithSearch(@Param("search") String search, Pageable pageable);
}


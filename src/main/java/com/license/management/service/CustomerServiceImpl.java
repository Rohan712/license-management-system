package com.license.management.service;

import com.license.management.dto.request.CustomerCreateRequest;
import com.license.management.dto.request.CustomerUpdateRequest;
import com.license.management.dto.response.CustomerDto;
import com.license.management.entity.Customer;
import com.license.management.entity.User;
import com.license.management.exception.BadRequestException;
import com.license.management.exception.ResourceNotFoundException;
import com.license.management.repository.CustomerRepository;
import com.license.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceImpl implements CustomerService {

	private final CustomerRepository customerRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public Page<CustomerDto> getAllCustomers(Pageable pageable, String search) {
		return customerRepository.findAllWithSearch(search, pageable)
				.map(this::toDto);
	}

	@Override
	public CustomerDto getCustomerById(Long id) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
		return toDto(customer);
	}

	@Override
	public Customer getCustomerEntityById(Long id) {
		return customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
	}

	@Override
	@Transactional
	public CustomerDto createCustomer(CustomerCreateRequest request) {
		if (userRepository.findByEmailIgnoreCase(request.getEmail()).isPresent()) {
			throw new BadRequestException("Email already exists");
		}

		User user = User.builder()
				.email(request.getEmail())
				.passwordHash(passwordEncoder.encode("defaultPassword123")) // Admin sets default password
				.role(User.UserRole.CUSTOMER)
				.build();
		user = userRepository.save(user);

		Customer customer = Customer.builder()
				.user(user)
				.name(request.getName())
				.phone(request.getPhone())
				.build();
		customer = customerRepository.save(customer);

		return toDto(customer);
	}

	@Override
	@Transactional
	public CustomerDto updateCustomer(Long id, CustomerUpdateRequest request) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		if (request.getName() != null) {
			customer.setName(request.getName());
		}
		if (request.getPhone() != null) {
			customer.setPhone(request.getPhone());
		}

		customer = customerRepository.save(customer);
		return toDto(customer);
	}

	@Override
	@Transactional
	public void deleteCustomer(Long id) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
		customerRepository.delete(customer);
	}

	private CustomerDto toDto(Customer customer) {
		return CustomerDto.builder()
				.id(customer.getId())
				.name(customer.getName())
				.email(customer.getUser().getEmail())
				.phone(customer.getPhone())
				.createdAt(customer.getCreatedAt())
				.updatedAt(customer.getUpdatedAt())
				.build();
	}
}


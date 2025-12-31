package com.license.management.service;

import com.license.management.dto.request.CustomerCreateRequest;
import com.license.management.dto.request.CustomerUpdateRequest;
import com.license.management.dto.response.CustomerDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.license.management.entity.Customer;

public interface CustomerService {
	Page<CustomerDto> getAllCustomers(Pageable pageable, String search);
	CustomerDto getCustomerById(Long id);
	Customer getCustomerEntityById(Long id);
	CustomerDto createCustomer(CustomerCreateRequest request);
	CustomerDto updateCustomer(Long id, CustomerUpdateRequest request);
	void deleteCustomer(Long id);
}


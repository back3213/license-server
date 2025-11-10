package com.storeworks.mpos.licenseserver.service;


import com.storeworks.mpos.licenseserver.entity.Customer;
import com.storeworks.mpos.licenseserver.repository.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Transactional
    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByCustomerId(customer.getCustomerId())) {
            throw new IllegalArgumentException(
                    "Customer ID already exists: " + customer.getCustomerId());
        }

        Customer saved = customerRepository.save(customer);
        log.info("Customer created: {}", saved.getCustomerId());
        return saved;
    }

    public Optional<Customer> getCustomer(String customerId) {
        return customerRepository.findByCustomerId(customerId);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Transactional
    public Customer updateCustomer(String customerId, Customer customerDetails) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found: " + customerId));

        customer.setCustomerName(customerDetails.getCustomerName());
        customer.setCompanyName(customerDetails.getCompanyName());
        customer.setEmail(customerDetails.getEmail());
        customer.setPhone(customerDetails.getPhone());
        customer.setAddress(customerDetails.getAddress());

        Customer updated = customerRepository.save(customer);
        log.info("Customer updated: {}", customerId);
        return updated;
    }

    @Transactional
    public void deleteCustomer(String customerId) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found: " + customerId));

        customerRepository.delete(customer);
        log.info("Customer deleted: {}", customerId);
    }
}
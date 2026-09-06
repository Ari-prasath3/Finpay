package com.finpay.customer.service.impl;

import java.util.List;
import com.finpay.customer.dto.CustomerRequest;
import com.finpay.customer.dto.CustomerResponse;
import com.finpay.customer.mapper.CustomerMapper;
import com.finpay.customer.entity.Customer;
import com.finpay.customer.service.CustomerService;
import com.finpay.customer.exception.DuplicateCustomerException;
import com.finpay.customer.exception.CustomerNotFoundException;
import org.springframework.stereotype.Service;
import com.finpay.customer.repository.CustomerRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.finpay.customer.util.CustomerIdGenerator;

@Service
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log= LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;

    private final CustomerIdGenerator customerIdGenerator;
    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CustomerIdGenerator customerIdGenerator) {
        this.customerRepository = customerRepository;
        this.customerIdGenerator=customerIdGenerator;
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {

        log.info("Creating customer with email={}", request.getEmail());

        if (customerRepository.existsByEmail(request.getEmail())) {

            log.error("Customer already exists with email={}", request.getEmail());

            throw new DuplicateCustomerException(
                    "Customer with the email already exists");
        }

        Customer customer = CustomerMapper.toEntity(request);

        customer.setCustomerId(
                customerIdGenerator.generate());
        Customer saved = customerRepository.save(customer);

        log.info("Customer created successfully. id={}, email={}",
                saved.getId(),
                saved.getEmail());

        return CustomerMapper.toResponse(saved);
    }



    @Override
    public CustomerResponse getCustomerById(Long id) {

        log.info("Fetching customer id={}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> {

                    log.error("Customer not found id={}", id);

                    return new CustomerNotFoundException(
                            "Customer not found with id : " + id);
                });

        log.info("Customer fetched successfully id={}", id);

        return CustomerMapper.toResponse(customer);
    }


    @Override
    public CustomerResponse getCustomerByCustomerId(String customerId){
        log.info("fetching by CUSTOMERID={}",customerId);

        Customer customer=customerRepository.findByCustomerId(customerId)
                .orElseThrow(()->{
                    log.error("customer not found customerId ={}",customerId);

                    return new CustomerNotFoundException(
                            "Customer Not Found with CUSTOMERID:"+customerId
                    );
                });

        log.info("Customer fetched successfully customerId={}",customerId);

        return CustomerMapper.toResponse(customer);
    }
    @Override
    public List<CustomerResponse> getAllCustomers() {

        log.info("Fetching all customers");

        List<CustomerResponse> customers = customerRepository.findAll()
                .stream()
                .map(CustomerMapper::toResponse)
                .toList();

        log.info("Total customers found={}", customers.size());

        return customers;
    }

    @Override
    public CustomerResponse updateCustomer(Long id,
                                           CustomerRequest request) {

        log.info("Updating customer id={}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> {

                    log.error("Customer not found id={}", id);

                    return new CustomerNotFoundException(
                            "Customer not found");
                });

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());

        Customer updated = customerRepository.save(customer);

        log.info("Customer updated successfully id={}", id);

        return CustomerMapper.toResponse(updated);
    }

    @Override
    public void deleteCustomer(Long id) {

        log.info("Deleting customer id={}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> {

                    log.error("Customer is  not found id={}", id);

                    return new CustomerNotFoundException(
                            "Customer not found");
                });

        customerRepository.delete(customer);

        log.info("Customer deleted successfully id={}", id);
    }


}

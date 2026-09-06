package com.finpay.customer.service.impl;

import com.finpay.customer.dto.CustomerRequest;
import com.finpay.customer.dto.CustomerResponse;
import com.finpay.customer.entity.Customer;
import com.finpay.customer.exception.CustomerNotFoundException;
import com.finpay.customer.exception.DuplicateCustomerException;
import com.finpay.customer.repository.CustomerRepository;
import com.finpay.customer.util.CustomerIdGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerIdGenerator customerIdGenerator;

    @InjectMocks
    private CustomerServiceImpl customerService;


    // =========================================================
    // CREATE CUSTOMER
    // =========================================================

    @Test
    void createCustomer_success() {

        // Arrange
        CustomerRequest request = new CustomerRequest();
        request.setFirstName("Ari");
        request.setLastName("Raj");
        request.setEmail("ari@gmail.com");

        Customer savedCustomer = new Customer();

        savedCustomer.setId(1L);
        savedCustomer.setCustomerId("CUS000001");
        savedCustomer.setFirstName("Ari");
        savedCustomer.setLastName("Raj");
        savedCustomer.setEmail("ari@gmail.com");

        when(customerRepository.existsByEmail("ari@gmail.com"))
                .thenReturn(false);

        when(customerIdGenerator.generate())
                .thenReturn("CUS000001");

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(savedCustomer);

        // Act
        CustomerResponse response =
                customerService.createCustomer(request);

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("CUS000001", response.getCustomerId());
        assertEquals("Ari", response.getFirstName());
        assertEquals("Raj", response.getLastName());
        assertEquals("ari@gmail.com", response.getEmail());

        verify(customerRepository)
                .existsByEmail("ari@gmail.com");

        verify(customerIdGenerator)
                .generate();

        verify(customerRepository)
                .save(any(Customer.class));
    }


    @Test
    void createCustomer_duplicateEmail() {

        // Arrange
        CustomerRequest request = new CustomerRequest();

        request.setFirstName("Ari");
        request.setLastName("Raj");
        request.setEmail("ari@gmail.com");

        when(customerRepository.existsByEmail("ari@gmail.com"))
                .thenReturn(true);

        // Act + Assert
        assertThrows(
                DuplicateCustomerException.class,
                () -> customerService.createCustomer(request)
        );

        verify(customerRepository)
                .existsByEmail("ari@gmail.com");

        verify(customerRepository, never())
                .save(any(Customer.class));

        verify(customerIdGenerator, never())
                .generate();
    }


    // =========================================================
    // GET CUSTOMER BY DATABASE ID
    // =========================================================

    @Test
    void getCustomerById_success() {

        // Arrange
        Customer customer = new Customer();

        customer.setId(1L);
        customer.setCustomerId("CUS000001");
        customer.setFirstName("Ari");
        customer.setLastName("Raj");
        customer.setEmail("ari@gmail.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        // Act
        CustomerResponse response =
                customerService.getCustomerById(1L);

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("CUS000001", response.getCustomerId());
        assertEquals("Ari", response.getFirstName());
        assertEquals("Raj", response.getLastName());
        assertEquals("ari@gmail.com", response.getEmail());

        verify(customerRepository)
                .findById(1L);
    }


    @Test
    void getCustomerById_notFound() {

        // Arrange
        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.getCustomerById(1L)
        );

        verify(customerRepository)
                .findById(1L);
    }


    // =========================================================
    // GET CUSTOMER BY CUSTOMER ID
    // =========================================================

    @Test
    void getCustomerByCustomerId_success() {

        // Arrange
        Customer customer = new Customer();

        customer.setId(1L);
        customer.setCustomerId("CUS000001");
        customer.setFirstName("Ari");
        customer.setLastName("Raj");
        customer.setEmail("ari@gmail.com");

        when(customerRepository.findByCustomerId("CUS000001"))
                .thenReturn(Optional.of(customer));

        // Act
        CustomerResponse response =
                customerService.getCustomerByCustomerId(
                        "CUS000001"
                );

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("CUS000001", response.getCustomerId());
        assertEquals("Ari", response.getFirstName());
        assertEquals("Raj", response.getLastName());
        assertEquals("ari@gmail.com", response.getEmail());

        verify(customerRepository)
                .findByCustomerId("CUS000001");
    }


    @Test
    void getCustomerByCustomerId_notFound() {

        // Arrange
        when(customerRepository.findByCustomerId("CUS000001"))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.getCustomerByCustomerId(
                        "CUS000001"
                )
        );

        verify(customerRepository)
                .findByCustomerId("CUS000001");
    }


    // =========================================================
    // GET ALL CUSTOMERS
    // =========================================================

    @Test
    void getAllCustomers_success() {

        // Arrange
        Customer c1 = new Customer();

        c1.setId(1L);
        c1.setCustomerId("CUS000001");
        c1.setFirstName("Ari");
        c1.setLastName("Raj");
        c1.setEmail("ari@gmail.com");

        Customer c2 = new Customer();

        c2.setId(2L);
        c2.setCustomerId("CUS000002");
        c2.setFirstName("John");
        c2.setLastName("Doe");
        c2.setEmail("john@gmail.com");

        when(customerRepository.findAll())
                .thenReturn(List.of(c1, c2));

        // Act
        List<CustomerResponse> customers =
                customerService.getAllCustomers();

        // Assert
        assertEquals(2, customers.size());

        assertEquals(
                "CUS000001",
                customers.get(0).getCustomerId()
        );

        assertEquals(
                "CUS000002",
                customers.get(1).getCustomerId()
        );

        verify(customerRepository)
                .findAll();
    }


    // =========================================================
    // UPDATE CUSTOMER
    // =========================================================

    @Test
    void updateCustomer_success() {

        // Arrange
        Customer existing = new Customer();

        existing.setId(1L);
        existing.setCustomerId("CUS000001");
        existing.setFirstName("Old");
        existing.setLastName("Name");
        existing.setEmail("old@gmail.com");

        CustomerRequest request = new CustomerRequest();

        request.setFirstName("New");
        request.setLastName("Name");
        request.setEmail("new@gmail.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(existing);

        // Act
        CustomerResponse response =
                customerService.updateCustomer(1L, request);

        // Assert
        assertEquals("CUS000001", response.getCustomerId());
        assertEquals("New", response.getFirstName());
        assertEquals("Name", response.getLastName());
        assertEquals("new@gmail.com", response.getEmail());

        verify(customerRepository)
                .findById(1L);

        verify(customerRepository)
                .save(any(Customer.class));
    }


    @Test
    void updateCustomer_notFound() {

        // Arrange
        CustomerRequest request = new CustomerRequest();

        request.setFirstName("New");
        request.setLastName("Name");
        request.setEmail("new@gmail.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.updateCustomer(
                        1L,
                        request
                )
        );

        verify(customerRepository)
                .findById(1L);

        verify(customerRepository, never())
                .save(any(Customer.class));
    }


    // =========================================================
    // DELETE CUSTOMER
    // =========================================================

    @Test
    void deleteCustomer_success() {

        // Arrange
        Customer customer = new Customer();

        customer.setId(1L);
        customer.setCustomerId("CUS000001");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        // Act
        customerService.deleteCustomer(1L);

        // Assert
        verify(customerRepository)
                .findById(1L);

        verify(customerRepository)
                .delete(customer);
    }


    @Test
    void deleteCustomer_notFound() {

        // Arrange
        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.deleteCustomer(1L)
        );

        verify(customerRepository)
                .findById(1L);

        verify(customerRepository, never())
                .delete(any());
    }
}
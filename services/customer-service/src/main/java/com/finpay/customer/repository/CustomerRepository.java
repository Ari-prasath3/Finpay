package com.finpay.customer.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.finpay.customer.entity.Customer;
import java.util.Optional;
import org.springframework.stereotype.Repository;


@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<Customer> findByCustomerId(String customerId);
}

package com.FinServe.product.repository;

import com.FinServe.product.entity.CustomerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerAccountRepository extends JpaRepository<CustomerAccount, Long> {
    List<CustomerAccount> findByCustomerId(Long customerId);
    Optional<CustomerAccount> findByIdAndCustomerId(Long id, Long customerId);
}

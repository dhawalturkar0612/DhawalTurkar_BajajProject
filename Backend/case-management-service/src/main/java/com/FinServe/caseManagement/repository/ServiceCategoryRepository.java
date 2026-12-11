package com.FinServe.caseManagement.repository;

import com.FinServe.caseManagement.entity.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
    List<ServiceCategory> findByActiveTrue();
    Optional<ServiceCategory> findByName(String name);
}

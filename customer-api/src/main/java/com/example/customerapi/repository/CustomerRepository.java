
package com.example.customerapi.repository;

import com.example.customerapi.domain.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<CustomerEntity, UUID> {
    Optional<CustomerEntity> findByEmailIgnoreCase(String email);
    List<CustomerEntity> findByNameContainingIgnoreCase(String name);
}

package com.example.customerapi.service;

import com.example.customerapi.dto.CustomerRequest;
import com.example.customerapi.dto.CustomerResponse;
import com.example.customerapi.enumF.Tier;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface CustomerServiceInterface {

    CustomerResponse create(CustomerRequest req);

    CustomerResponse getById(UUID id);

    CustomerResponse getByEmail(String email);

    List<CustomerResponse> findByName(String name);

    CustomerResponse update(UUID id, CustomerRequest req);

    void delete(UUID id);

    public Tier computeTier(BigDecimal annualSpend, OffsetDateTime lastPurchaseDate);
}

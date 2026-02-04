package com.example.customerapi.service;

import com.example.customerapi.domain.CustomerEntity;
import com.example.customerapi.dto.CustomerRequest;
import com.example.customerapi.dto.CustomerResponse;
import com.example.customerapi.enumF.Tier;
import com.example.customerapi.exception.DataNotFoundException;
import com.example.customerapi.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerServiceInterface {

    private final CustomerRepository repository;

    // Predefined BigDecimal constants (avoid "new")
    private static final BigDecimal TEN_THOUSAND = BigDecimal.valueOf(10000);
    private static final BigDecimal ONE_THOUSAND = BigDecimal.valueOf(1000);

    @Override
    public CustomerResponse create(CustomerRequest req) {
        log.info("Creating customer: name={}, email={}", req.getName(), req.getEmail());

        // Use builder instead of "new"
        CustomerEntity e = CustomerEntity.builder()
                .name(req.getName())
                .email(req.getEmail())
                .annualSpend(req.getAnnualSpend())
                .lastPurchaseDate(req.getLastPurchaseDate())
                .build();

        CustomerEntity saved = repository.save(e);
        log.debug("Created customer with id={}", saved.getId());
        return mapEntityToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getById(UUID id) {
        log.debug("Fetching customer by id={}", id);
        CustomerEntity e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Customer not found"));
        return mapEntityToResponse(e);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getByEmail(String email) {
        log.debug("Fetching customer by email={}", email);
        CustomerEntity e = repository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new DataNotFoundException("Customer not found"));
        return mapEntityToResponse(e);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> findByName(String name) {
        log.debug("Searching customers by name contains={}", name);
        return repository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerResponse update(UUID id, CustomerRequest req) {
        log.info("Updating customer id={} name={} email={}", id, req.getName(), req.getEmail());
        CustomerEntity e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Customer not found"));

        // Update fields without "new"
        e.setName(req.getName());
        e.setEmail(req.getEmail());
        e.setAnnualSpend(req.getAnnualSpend());
        e.setLastPurchaseDate(req.getLastPurchaseDate());

        return mapEntityToResponse(e);
    }

    @Override
    public void delete(UUID id) {
        log.warn("Deleting customer id={}", id);
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("Customer not found");
        }
        repository.deleteById(id);
    }

    private CustomerResponse mapEntityToResponse(CustomerEntity e) {
        CustomerResponse resp = CustomerResponse.builder()
                .id(e.getId())
                .name(e.getName())
                .email(e.getEmail())
                .annualSpend(e.getAnnualSpend())
                .lastPurchaseDate(e.getLastPurchaseDate())
                .build();

        Tier tier = computeTier(e.getAnnualSpend(), e.getLastPurchaseDate());
        resp.setTier(tier);
        return resp;
    }

    public Tier computeTier(BigDecimal annualSpend, OffsetDateTime lastPurchaseDate) {
        BigDecimal spend = annualSpend == null ? BigDecimal.ZERO : annualSpend;
        boolean within12Months = isWithinMonths(lastPurchaseDate, 12);
        boolean within6Months = isWithinMonths(lastPurchaseDate, 6);

        Tier tier;
        if (spend.compareTo(TEN_THOUSAND) >= 0 && within6Months) {
            tier = Tier.Platinum;
        } else if (spend.compareTo(ONE_THOUSAND) >= 0 && spend.compareTo(TEN_THOUSAND) < 0 && within12Months) {
            tier = Tier.Gold;
        } else {
            tier = Tier.Silver;
        }
        log.debug("Computed tier={} for spend={} lastPurchaseDate={} (6m={}, 12m={})",
                tier, spend, lastPurchaseDate, within6Months, within12Months);
        return tier;
    }

    private boolean isWithinMonths(OffsetDateTime date, int months) {
        if (date == null) return false;
        OffsetDateTime threshold = OffsetDateTime.now().minus(months, ChronoUnit.MONTHS);
        return !date.isBefore(threshold);
    }
}


package com.example.customerapi.controller;

import com.example.customerapi.dto.CustomerRequest;
import com.example.customerapi.dto.CustomerResponse;
import com.example.customerapi.exception.DataNotFoundException;
import com.example.customerapi.service.CustomerServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/customers")
@Validated
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerServiceImpl service;

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        log.info("HTTP POST /customers body=name:{} email:{}", request.getName(), request.getEmail());
        CustomerResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable("id") UUID id) {
        log.debug("HTTP GET /customers/{}", id);
        return service.getById(id);
    }

    @GetMapping
    public ResponseEntity<?> getByQuery(@RequestParam(required = false) String email,
                                      @RequestParam(required = false) String name) {
        log.debug("HTTP GET /customers?email={}&name={}", email, name);
        if (email != null && name != null) {
            throw new IllegalArgumentException("Provide either 'email' or 'name', not both");
        }
        if (email != null) {
            return ResponseEntity.ok(service.getByEmail(email));
        }
        if (name != null) {
            List<CustomerResponse> list = service.findByName(name);
            if (list.isEmpty()) throw new DataNotFoundException("Customer not found");
            return ResponseEntity.ok(list);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Query param 'email' or 'name' is required");
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable("id") UUID id, @Valid @RequestBody CustomerRequest request) {
        log.info("HTTP PUT /customers/{}", id);
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") UUID id) {
        log.warn("HTTP DELETE /customers/{}", id);
        service.delete(id);
    }
}

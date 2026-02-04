
package com.example.customerapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = false)
public class CustomerRequest {

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "email is required")
    @Email(message = "email must be valid")
    private String email;

    @PositiveOrZero(message = "annualSpend must be positive or zero")
    private BigDecimal annualSpend;

    @PastOrPresent(message = "lastPurchaseDate must be in the past or present")
    private OffsetDateTime lastPurchaseDate;
}

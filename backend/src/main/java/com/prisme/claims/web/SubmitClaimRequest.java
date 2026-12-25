package com.prisme.claims.web;

import com.prisme.claims.ClaimType;
import com.prisme.claims.domain.PolicyNumber;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

record SubmitClaimRequest(
        @NotBlank @Pattern(regexp = PolicyNumber.FORMAT, message = "doit respecter le format POL-12345678")
        String policyNumber,

        @NotNull ClaimType type,
        @NotNull @PastOrPresent LocalDate incidentDate,
        @NotNull @Valid LocationRequest location,
        @NotBlank @Size(max = 4000) String description,

        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 13, fraction = 2)
        BigDecimal claimedAmount) {

    record LocationRequest(
            @Size(max = 255) String street,
            @NotBlank @Size(max = 20) String postalCode,
            @NotBlank @Size(max = 100) String city,

            @NotBlank @Pattern(regexp = "^[A-Z]{2}$", message = "doit être un code pays à deux lettres (ISO 3166-1)")
            String country) {}
}

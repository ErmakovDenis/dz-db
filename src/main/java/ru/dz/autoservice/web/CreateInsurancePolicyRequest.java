package ru.dz.autoservice.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateInsurancePolicyRequest(
        @NotBlank @Size(max = 64) String policyNumber,
        @NotBlank @Size(max = 120) String insurer,
        @NotNull LocalDate validFrom,
        @NotNull LocalDate validTo,
        @NotNull @DecimalMin("0.01") BigDecimal coverageAmount,
        @NotNull Long carId
) {
}

package ru.dz.autoservice.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import ru.dz.autoservice.entity.InsurancePolicy;

public interface InsurancePolicyService {

    InsurancePolicy create(
            String policyNumber,
            String insurer,
            LocalDate validFrom,
            LocalDate validTo,
            BigDecimal coverageAmount,
            Long carId
    );

    InsurancePolicy getById(Long id);

    InsurancePolicy findByLicensePlate(String licensePlate);
}

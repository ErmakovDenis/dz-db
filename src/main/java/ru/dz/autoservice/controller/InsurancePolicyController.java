package ru.dz.autoservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.dz.autoservice.entity.InsurancePolicy;
import ru.dz.autoservice.service.InsurancePolicyService;
import ru.dz.autoservice.web.CreateInsurancePolicyRequest;

@RestController
@RequestMapping("/api/insurance-policies")
@RequiredArgsConstructor
public class InsurancePolicyController {

    private final InsurancePolicyService insurancePolicyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InsurancePolicy create(@Valid @RequestBody CreateInsurancePolicyRequest request) {
        return insurancePolicyService.create(
                request.policyNumber(),
                request.insurer(),
                request.validFrom(),
                request.validTo(),
                request.coverageAmount(),
                request.carId()
        );
    }

    @GetMapping("/{id}")
    public InsurancePolicy getById(@PathVariable Long id) {
        return insurancePolicyService.getById(id);
    }

    @GetMapping("/by-license-plate")
    public InsurancePolicy findByLicensePlate(@RequestParam String licensePlate) {
        return insurancePolicyService.findByLicensePlate(licensePlate);
    }
}

package ru.dz.autoservice.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dz.autoservice.entity.Car;
import ru.dz.autoservice.entity.InsurancePolicy;
import ru.dz.autoservice.exception.BusinessException;
import ru.dz.autoservice.exception.ResourceNotFoundException;
import ru.dz.autoservice.repository.CarRepository;
import ru.dz.autoservice.repository.InsurancePolicyRepository;
import ru.dz.autoservice.service.InsurancePolicyService;

@Service
@RequiredArgsConstructor
@Transactional
public class InsurancePolicyServiceImpl implements InsurancePolicyService {

    private final InsurancePolicyRepository insurancePolicyRepository;
    private final CarRepository carRepository;

    @Override
    public InsurancePolicy create(
            String policyNumber,
            String insurer,
            LocalDate validFrom,
            LocalDate validTo,
            BigDecimal coverageAmount,
            Long carId
    ) {
        if (validTo.isBefore(validFrom)) {
            throw new BusinessException("validTo must be after validFrom");
        }

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: id=" + carId));

        if (car.getInsurancePolicy() != null) {
            throw new BusinessException("Car already has an insurance policy: carId=" + carId);
        }

        InsurancePolicy policy = new InsurancePolicy(
                policyNumber, insurer, validFrom, validTo, coverageAmount
        );
        policy.setCar(car);
        car.setInsurancePolicy(policy);
        return insurancePolicyRepository.save(policy);
    }

    @Override
    public InsurancePolicy getById(Long id) {
        return insurancePolicyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance policy not found: id=" + id));
    }

    @Override
    public InsurancePolicy findByLicensePlate(String licensePlate) {
        return insurancePolicyRepository.findByCarLicensePlateNative(licensePlate)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Insurance policy not found for license plate=" + licensePlate));
    }
}

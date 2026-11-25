package ru.dz.autoservice.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.dz.autoservice.entity.InsurancePolicy;

public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, Long> {

    Optional<InsurancePolicy> findByPolicyNumber(String policyNumber);

    @Query(
            value = """
                    SELECT ip.*
                    FROM insurance_policies ip
                    JOIN cars c ON c.id = ip.car_id
                    WHERE c.license_plate = :licensePlate
                    """,
            nativeQuery = true
    )
    Optional<InsurancePolicy> findByCarLicensePlateNative(@Param("licensePlate") String licensePlate);
}

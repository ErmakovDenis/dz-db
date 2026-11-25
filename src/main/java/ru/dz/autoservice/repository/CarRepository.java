package ru.dz.autoservice.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.dz.autoservice.entity.Car;

public interface CarRepository extends JpaRepository<Car, Long> {

    Optional<Car> findByVin(String vin);

    List<Car> findByBrandIgnoreCase(String brand);

    @Query("select c from Car c where c.owner.id = :ownerId")
    List<Car> findAllByOwnerId(@Param("ownerId") Long ownerId);
}

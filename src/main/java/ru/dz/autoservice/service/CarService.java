package ru.dz.autoservice.service;

import java.util.List;
import ru.dz.autoservice.entity.Car;

public interface CarService {

    Car create(String vin, String brand, String model, Integer year, String licensePlate, Long ownerId);

    Car getById(Long id);

    List<Car> findByBrand(String brand);

    List<Car> findByOwnerId(Long ownerId);
}

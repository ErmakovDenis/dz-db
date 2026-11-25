package ru.dz.autoservice.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dz.autoservice.entity.Car;
import ru.dz.autoservice.entity.Owner;
import ru.dz.autoservice.exception.ResourceNotFoundException;
import ru.dz.autoservice.repository.CarRepository;
import ru.dz.autoservice.repository.OwnerRepository;
import ru.dz.autoservice.service.CarService;

@Service
@RequiredArgsConstructor
@Transactional
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final OwnerRepository ownerRepository;

    @Override
    public Car create(String vin, String brand, String model, Integer year, String licensePlate, Long ownerId) {
        Owner owner = ownerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found: id=" + ownerId));

        Car car = new Car(vin, brand, model, year, licensePlate);
        car.setOwner(owner);
        return carRepository.save(car);
    }

    @Override
    public Car getById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: id=" + id));
    }

    @Override
    public List<Car> findByBrand(String brand) {
        return carRepository.findByBrandIgnoreCase(brand);
    }

    @Override
    public List<Car> findByOwnerId(Long ownerId) {
        if (!ownerRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Owner not found: id=" + ownerId);
        }
        return carRepository.findAllByOwnerId(ownerId);
    }
}

package ru.dz.autoservice.controller;

import jakarta.validation.Valid;
import java.util.List;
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
import ru.dz.autoservice.entity.Car;
import ru.dz.autoservice.service.CarService;
import ru.dz.autoservice.web.CreateCarRequest;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Car create(@Valid @RequestBody CreateCarRequest request) {
        return carService.create(
                request.vin(),
                request.brand(),
                request.model(),
                request.year(),
                request.licensePlate(),
                request.ownerId()
        );
    }

    @GetMapping("/{id}")
    public Car getById(@PathVariable Long id) {
        return carService.getById(id);
    }

    @GetMapping
    public List<Car> findByBrand(@RequestParam String brand) {
        return carService.findByBrand(brand);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<Car> findByOwner(@PathVariable Long ownerId) {
        return carService.findByOwnerId(ownerId);
    }
}

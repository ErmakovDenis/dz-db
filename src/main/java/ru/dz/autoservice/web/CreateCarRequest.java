package ru.dz.autoservice.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCarRequest(
        @NotBlank @Size(min = 17, max = 17) String vin,
        @NotBlank @Size(max = 80) String brand,
        @NotBlank @Size(max = 80) String model,
        @NotNull @Min(1950) @Max(2100) Integer year,
        @NotBlank @Size(max = 20) String licensePlate,
        @NotNull Long ownerId
) {
}

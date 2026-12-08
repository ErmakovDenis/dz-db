package ru.dz.autoservice.model;

public record ServiceRating(
        Long serviceId,
        String code,
        String name,
        long totalCost,
        Long place
) {
}

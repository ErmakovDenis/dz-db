package ru.dz.autoservice.model;

import java.math.BigDecimal;
import ru.dz.autoservice.entity.ServiceItem;

public record ServiceItemDto(
        Long id,
        String code,
        String name,
        String description,
        BigDecimal basePrice,
        boolean active
) {
    public static ServiceItemDto from(ServiceItem item) {
        return new ServiceItemDto(
                item.getId(),
                item.getCode(),
                item.getName(),
                item.getDescription(),
                item.getBasePrice(),
                item.isActive()
        );
    }
}

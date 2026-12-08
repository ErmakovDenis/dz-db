package ru.dz.autoservice.service;

import java.math.BigDecimal;
import java.util.List;
import ru.dz.autoservice.model.ServiceItemDto;

public interface ServiceItemService {

    ServiceItemDto create(String code, String name, String description, BigDecimal basePrice);

    ServiceItemDto update(Long id, String name, String description, BigDecimal basePrice);

    ServiceItemDto getById(Long id);

    List<ServiceItemDto> findActive();
}

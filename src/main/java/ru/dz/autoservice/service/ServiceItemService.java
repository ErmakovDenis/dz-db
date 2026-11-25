package ru.dz.autoservice.service;

import java.math.BigDecimal;
import java.util.List;
import ru.dz.autoservice.entity.ServiceItem;

public interface ServiceItemService {

    ServiceItem create(String code, String name, String description, BigDecimal basePrice);

    ServiceItem getById(Long id);

    List<ServiceItem> findActive();
}

package ru.dz.autoservice.service.impl;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dz.autoservice.entity.ServiceItem;
import ru.dz.autoservice.exception.ResourceNotFoundException;
import ru.dz.autoservice.repository.ServiceItemRepository;
import ru.dz.autoservice.service.ServiceItemService;

@Service
@RequiredArgsConstructor
@Transactional
public class ServiceItemServiceImpl implements ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    @Override
    public ServiceItem create(String code, String name, String description, BigDecimal basePrice) {
        return serviceItemRepository.save(new ServiceItem(code, name, description, basePrice));
    }

    @Override
    public ServiceItem getById(Long id) {
        return serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service item not found: id=" + id));
    }

    @Override
    public List<ServiceItem> findActive() {
        return serviceItemRepository.findByActiveTrue();
    }
}

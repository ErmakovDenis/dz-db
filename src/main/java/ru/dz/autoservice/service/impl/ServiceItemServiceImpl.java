package ru.dz.autoservice.service.impl;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dz.autoservice.entity.ServiceItem;
import ru.dz.autoservice.exception.ResourceNotFoundException;
import ru.dz.autoservice.model.ServiceItemDto;
import ru.dz.autoservice.repository.ServiceItemRepository;
import ru.dz.autoservice.service.ServiceItemService;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ServiceItemServiceImpl implements ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    @Override
    @CacheEvict(cacheNames = "services", allEntries = true)
    public ServiceItemDto create(String code, String name, String description, BigDecimal basePrice) {
        ServiceItem saved = serviceItemRepository.save(new ServiceItem(code, name, description, basePrice));
        return ServiceItemDto.from(saved);
    }

    @Override
    @CacheEvict(cacheNames = "services", key = "#id")
    public ServiceItemDto update(Long id, String name, String description, BigDecimal basePrice) {
        ServiceItem item = serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service item not found: id=" + id));
        item.setName(name);
        item.setDescription(description);
        item.setBasePrice(basePrice);
        return ServiceItemDto.from(item);
    }

    @Override
    @Cacheable(cacheNames = "services", key = "#id")
    @Transactional(readOnly = true)
    public ServiceItemDto getById(Long id) {
        log.info("cache miss service {}", id);
        ServiceItem item = serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service item not found: id=" + id));
        return ServiceItemDto.from(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceItemDto> findActive() {
        return serviceItemRepository.findByActiveTrue().stream()
                .map(ServiceItemDto::from)
                .toList();
    }
}

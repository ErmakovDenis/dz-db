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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.dz.autoservice.entity.ServiceItem;
import ru.dz.autoservice.service.ServiceItemService;
import ru.dz.autoservice.web.CreateServiceItemRequest;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceItemController {

    private final ServiceItemService serviceItemService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceItem create(@Valid @RequestBody CreateServiceItemRequest request) {
        return serviceItemService.create(
                request.code(),
                request.name(),
                request.description(),
                request.basePrice()
        );
    }

    @GetMapping("/{id}")
    public ServiceItem getById(@PathVariable Long id) {
        return serviceItemService.getById(id);
    }

    @GetMapping
    public List<ServiceItem> findActive() {
        return serviceItemService.findActive();
    }
}

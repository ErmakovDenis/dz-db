package ru.dz.autoservice.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.dz.autoservice.model.ServiceItemDto;
import ru.dz.autoservice.service.ServiceItemService;
import ru.dz.autoservice.web.CreateServiceItemRequest;
import ru.dz.autoservice.web.UpdateServiceItemRequest;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceItemController {

    private final ServiceItemService serviceItemService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceItemDto create(@Valid @RequestBody CreateServiceItemRequest request) {
        return serviceItemService.create(
                request.code(),
                request.name(),
                request.description(),
                request.basePrice()
        );
    }

    @PutMapping("/{id}")
    public ServiceItemDto update(@PathVariable Long id, @Valid @RequestBody UpdateServiceItemRequest request) {
        return serviceItemService.update(id, request.name(), request.description(), request.basePrice());
    }

    @GetMapping("/{id}")
    public ServiceItemDto getById(@PathVariable Long id) {
        return serviceItemService.getById(id);
    }

    @GetMapping
    public List<ServiceItemDto> findActive() {
        return serviceItemService.findActive();
    }
}

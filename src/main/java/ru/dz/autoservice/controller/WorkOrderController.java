package ru.dz.autoservice.controller;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.dz.autoservice.entity.WorkOrder;
import ru.dz.autoservice.entity.WorkOrderStatus;
import ru.dz.autoservice.service.WorkOrderFilter;
import ru.dz.autoservice.service.WorkOrderService;
import ru.dz.autoservice.web.CreateWorkOrderRequest;

@RestController
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkOrder create(@Valid @RequestBody CreateWorkOrderRequest request) {
        return workOrderService.create(
                request.orderDate(),
                request.cost(),
                request.status(),
                request.comment(),
                request.carId(),
                request.serviceItemId()
        );
    }

    @GetMapping("/{id}")
    public WorkOrder getById(@PathVariable Long id) {
        return workOrderService.getById(id);
    }

    @GetMapping("/by-status")
    public List<WorkOrder> findByStatus(@RequestParam WorkOrderStatus status) {
        return workOrderService.findByStatus(status);
    }

    @GetMapping("/by-vin")
    public List<WorkOrder> findByCarVin(@RequestParam String vin) {
        return workOrderService.findByCarVin(vin);
    }

    @GetMapping("/search")
    public List<WorkOrder> search(
            @RequestParam(required = false) WorkOrderStatus status,
            @RequestParam(required = false) Long carId,
            @RequestParam(required = false) Long serviceItemId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) BigDecimal minCost,
            @RequestParam(required = false) BigDecimal maxCost
    ) {
        return workOrderService.search(new WorkOrderFilter(
                status, carId, serviceItemId, dateFrom, dateTo, minCost, maxCost
        ));
    }

    @PatchMapping("/{id}/status")
    public WorkOrder updateStatus(@PathVariable Long id, @RequestParam WorkOrderStatus status) {
        return workOrderService.updateStatus(id, status);
    }
}

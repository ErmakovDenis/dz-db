package ru.dz.autoservice.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import ru.dz.autoservice.entity.WorkOrderStatus;

public record WorkOrderFilter(
        WorkOrderStatus status,
        Long carId,
        Long serviceItemId,
        LocalDate dateFrom,
        LocalDate dateTo,
        BigDecimal minCost,
        BigDecimal maxCost
) {
}

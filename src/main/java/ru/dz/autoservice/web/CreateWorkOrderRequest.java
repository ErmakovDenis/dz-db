package ru.dz.autoservice.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import ru.dz.autoservice.entity.WorkOrderStatus;

public record CreateWorkOrderRequest(
        @NotNull LocalDate orderDate,
        @NotNull @DecimalMin("0.01") BigDecimal cost,
        @NotNull WorkOrderStatus status,
        @Size(max = 500) String comment,
        @NotNull Long carId,
        @NotNull Long serviceItemId
) {
}

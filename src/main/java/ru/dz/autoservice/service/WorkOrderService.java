package ru.dz.autoservice.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import ru.dz.autoservice.entity.WorkOrder;
import ru.dz.autoservice.entity.WorkOrderStatus;

public interface WorkOrderService {

    WorkOrder create(
            LocalDate orderDate,
            BigDecimal cost,
            WorkOrderStatus status,
            String comment,
            Long carId,
            Long serviceItemId
    );

    WorkOrder getById(Long id);

    List<WorkOrder> findByStatus(WorkOrderStatus status);

    List<WorkOrder> findByCarVin(String vin);

    List<WorkOrder> search(WorkOrderFilter filter);

    WorkOrder updateStatus(Long id, WorkOrderStatus status);
}

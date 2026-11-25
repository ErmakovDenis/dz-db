package ru.dz.autoservice.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.dz.autoservice.entity.WorkOrder;
import ru.dz.autoservice.entity.WorkOrderStatus;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    List<WorkOrder> findByStatus(WorkOrderStatus status);

    @Query("""
            select wo from WorkOrder wo
            where wo.car.vin = :vin
            order by wo.orderDate desc
            """)
    List<WorkOrder> findAllByCarVin(@Param("vin") String vin);
}

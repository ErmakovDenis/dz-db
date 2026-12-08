package ru.dz.autoservice.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dz.autoservice.entity.Car;
import ru.dz.autoservice.entity.ServiceItem;
import ru.dz.autoservice.entity.WorkOrder;
import ru.dz.autoservice.entity.WorkOrderStatus;
import ru.dz.autoservice.exception.RateLimitExceededException;
import ru.dz.autoservice.exception.ResourceNotFoundException;
import ru.dz.autoservice.repository.CarRepository;
import ru.dz.autoservice.repository.ServiceItemRepository;
import ru.dz.autoservice.repository.WorkOrderRepository;
import ru.dz.autoservice.service.RateLimiter;
import ru.dz.autoservice.service.ServiceRatingService;
import ru.dz.autoservice.service.WorkOrderFilter;
import ru.dz.autoservice.service.WorkOrderService;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkOrderServiceImpl implements WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final CarRepository carRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final EntityManager entityManager;
    private final RateLimiter rateLimiter;
    private final ServiceRatingService serviceRatingService;

    @Value("${autoservice.rate-limit.work-orders-per-minute:3}")
    private int workOrdersPerMinute;

    @Override
    public WorkOrder create(
            LocalDate orderDate,
            BigDecimal cost,
            WorkOrderStatus status,
            String comment,
            Long carId,
            Long serviceItemId
    ) {
        if (!rateLimiter.tryAcquire("work-order:car:" + carId, workOrdersPerMinute, Duration.ofMinutes(1))) {
            throw new RateLimitExceededException(
                    "Лимит заказ-нарядов исчерпан: не больше " + workOrdersPerMinute
                            + " в минуту на автомобиль id=" + carId);
        }

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: id=" + carId));
        ServiceItem serviceItem = serviceItemRepository.findById(serviceItemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service item not found: id=" + serviceItemId));

        WorkOrder workOrder = new WorkOrder(orderDate, cost, status, comment);
        workOrder.setCar(car);
        workOrder.setServiceItem(serviceItem);
        WorkOrder saved = workOrderRepository.save(workOrder);
        serviceRatingService.addCost(serviceItemId, cost);
        return saved;
    }

    @Override
    public WorkOrder getById(Long id) {
        return workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work order not found: id=" + id));
    }

    @Override
    public List<WorkOrder> findByStatus(WorkOrderStatus status) {
        return workOrderRepository.findByStatus(status);
    }

    @Override
    public List<WorkOrder> findByCarVin(String vin) {
        return workOrderRepository.findAllByCarVin(vin);
    }

    @Override
    public List<WorkOrder> search(WorkOrderFilter filter) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<WorkOrder> query = cb.createQuery(WorkOrder.class);
        Root<WorkOrder> root = query.from(WorkOrder.class);

        List<Predicate> predicates = new ArrayList<>();

        if (filter.status() != null) {
            predicates.add(cb.equal(root.get("status"), filter.status()));
        }
        if (filter.carId() != null) {
            predicates.add(cb.equal(root.get("car").get("id"), filter.carId()));
        }
        if (filter.serviceItemId() != null) {
            predicates.add(cb.equal(root.get("serviceItem").get("id"), filter.serviceItemId()));
        }
        if (filter.dateFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("orderDate"), filter.dateFrom()));
        }
        if (filter.dateTo() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("orderDate"), filter.dateTo()));
        }
        if (filter.minCost() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("cost"), filter.minCost()));
        }
        if (filter.maxCost() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("cost"), filter.maxCost()));
        }

        query.select(root).where(predicates.toArray(Predicate[]::new)).orderBy(cb.desc(root.get("orderDate")));
        return entityManager.createQuery(query).getResultList();
    }

    @Override
    public WorkOrder updateStatus(Long id, WorkOrderStatus status) {
        WorkOrder workOrder = getById(id);
        workOrder.setStatus(status);
        return workOrder;
    }
}

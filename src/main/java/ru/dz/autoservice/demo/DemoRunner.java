package ru.dz.autoservice.demo;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import ru.dz.autoservice.entity.Car;
import ru.dz.autoservice.entity.InsurancePolicy;
import ru.dz.autoservice.entity.Owner;
import ru.dz.autoservice.entity.WorkOrderStatus;
import ru.dz.autoservice.exception.ResourceNotFoundException;
import ru.dz.autoservice.model.ServiceItemDto;
import ru.dz.autoservice.service.CarService;
import ru.dz.autoservice.service.InsurancePolicyService;
import ru.dz.autoservice.service.OwnerService;
import ru.dz.autoservice.service.ServiceItemService;
import ru.dz.autoservice.service.WorkOrderFilter;
import ru.dz.autoservice.service.WorkOrderService;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "autoservice.demo.enabled", havingValue = "true")
public class DemoRunner implements ApplicationRunner {

    private static final String PHONE = "+79001234567";
    private static final String VIN = "XTA210990Y1234567";
    private static final String PLATE = "A123BC777";

    private final OwnerService ownerService;
    private final CarService carService;
    private final InsurancePolicyService insurancePolicyService;
    private final ServiceItemService serviceItemService;
    private final WorkOrderService workOrderService;

    @Override
    public void run(ApplicationArguments args) {
        Owner owner = ensureOwner();
        Car car = ensureCar(owner.getId());
        ensurePolicy(car.getId());
        ServiceItemDto oil = ensureService("OIL-CHANGE", "Замена масла", "масло + фильтр", "3500.00");
        ServiceItemDto diag = ensureService("DIAG", "Диагностика", "компьютерная", "2500.00");

        if (workOrderService.findByCarVin(VIN).isEmpty()) {
            workOrderService.create(
                    LocalDate.of(2026, 11, 20), new BigDecimal("3500.00"),
                    WorkOrderStatus.DONE, "ТО", car.getId(), oil.id());
            workOrderService.create(
                    LocalDate.of(2026, 11, 24), new BigDecimal("2500.00"),
                    WorkOrderStatus.IN_PROGRESS, "ошибки", car.getId(), diag.id());
        }

        log.info("demo ok, ownerId={}, carId={}", owner.getId(), car.getId());
        log.info("by status: {}", workOrderService.findByStatus(WorkOrderStatus.IN_PROGRESS).size());
        log.info("by vin: {}", workOrderService.findByCarVin(VIN).size());
        log.info("native: {}", insurancePolicyService.findByLicensePlate(PLATE).getPolicyNumber());
        log.info("criteria: {}", workOrderService.search(new WorkOrderFilter(
                WorkOrderStatus.DONE, null, null, null, null, new BigDecimal("3000.00"), null
        )).size());
    }

    private Owner ensureOwner() {
        try {
            return ownerService.findByPhone(PHONE);
        } catch (ResourceNotFoundException e) {
            return ownerService.create("Иванов Иван", PHONE, "ivanov@mail.ru");
        }
    }

    private Car ensureCar(Long ownerId) {
        return carService.findByOwnerId(ownerId).stream()
                .filter(c -> VIN.equals(c.getVin()))
                .findFirst()
                .orElseGet(() -> carService.create(VIN, "Lada", "Vesta", 2022, PLATE, ownerId));
    }

    private InsurancePolicy ensurePolicy(Long carId) {
        try {
            return insurancePolicyService.findByLicensePlate(PLATE);
        } catch (ResourceNotFoundException e) {
            return insurancePolicyService.create(
                    "OSAGO-2026-0001", "Ингосстрах",
                    LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                    new BigDecimal("400000.00"), carId);
        }
    }

    private ServiceItemDto ensureService(String code, String name, String description, String price) {
        return serviceItemService.findActive().stream()
                .filter(s -> code.equals(s.code()))
                .findFirst()
                .orElseGet(() -> serviceItemService.create(code, name, description, new BigDecimal(price)));
    }
}

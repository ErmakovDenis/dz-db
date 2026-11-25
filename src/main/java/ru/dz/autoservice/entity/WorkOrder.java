package ru.dz.autoservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "work_orders")
@Getter
@Setter
@NoArgsConstructor
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private WorkOrderStatus status;

    @Column(length = 500)
    private String comment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    @JsonIgnoreProperties({"owner", "insurancePolicy", "workOrders"})
    private Car car;

    @ManyToOne(optional = false)
    @JoinColumn(name = "service_item_id", nullable = false)
    @JsonIgnoreProperties({"workOrders"})
    private ServiceItem serviceItem;

    public WorkOrder(LocalDate orderDate, BigDecimal cost, WorkOrderStatus status, String comment) {
        this.orderDate = orderDate;
        this.cost = cost;
        this.status = status;
        this.comment = comment;
    }
}

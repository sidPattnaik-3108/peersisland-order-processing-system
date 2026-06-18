package com.company.orderprocessing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false)
    private String productId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "line_total", nullable = false)
    private BigDecimal lineTotal;

    /**
     * This automatically calculates the line total right before saving to the database
     */
    @PrePersist
    @PreUpdate
    public void calculateLineTotal() {
        if (this.unitPrice != null && this.quantity != null) {
            this.lineTotal = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity));
        } else {
            this.lineTotal = BigDecimal.ZERO;
        }
    }
}

package com.traveltour.traveltour2.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cancellations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cancellation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Column(length = 20, nullable = false)
    private String status; // PENDING, APPROVED, REJECTED, COMPLETED

    @Column(nullable = false)
    private LocalDateTime cancelledAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (cancelledAt == null) {
            cancelledAt = LocalDateTime.now();
        }
    }
}

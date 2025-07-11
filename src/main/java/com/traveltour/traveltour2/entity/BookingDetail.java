package com.traveltour.traveltour2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "booking_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString

public class BookingDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(length = 100)
    private String participantName;

    @Column(length = 100)
    private String participantEmail;

    @Column(length = 20)
    private String participantPhone;

    private Integer age;

    @Column(length = 20)
    private String gender; // MALE, FEMALE, OTHER

    @Column(columnDefinition = "TEXT")
    private String specialRequest;

    @Column(nullable = false)
    private LocalDateTime reservedAt;

    @Column(length = 20, nullable = false)
    private String status; // RESERVED, CONFIRMED, EXPIRED, CANCELLED

    @PrePersist
    protected void onCreate() {
        if (reservedAt == null) {
            reservedAt = LocalDateTime.now();
        }
    }
}

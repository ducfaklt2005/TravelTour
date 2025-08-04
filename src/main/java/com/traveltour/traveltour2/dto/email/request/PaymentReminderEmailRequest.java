package com.traveltour.traveltour2.dto.email.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentReminderEmailRequest {

    private String customerEmail;
    private String customerName;
    private Long bookingId;
    private String tourName;
    private BigDecimal finalAmount;
    private LocalDateTime expiresAt;
    private Integer minutesRemaining;
}

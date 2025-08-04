package com.traveltour.traveltour2.dto.email.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingConfirmationEmailRequest {

    private String customerEmail;
    private String customerName;
    private Long bookingId;
    private String tourName;
    private LocalDateTime tourStartDate;
    private LocalDateTime tourEndDate;
    private Integer numberOfPeople;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String paymentStatus;
    private List<PassengerInfo> passengers;
    private String qrCodeUrl;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PassengerInfo {
        private String name;
        private String seatNumber;
        private Integer age;
        private String gender;
    }
}

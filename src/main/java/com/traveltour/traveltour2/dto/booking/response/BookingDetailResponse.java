package com.traveltour.traveltour2.dto.booking.response;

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
public class BookingDetailResponse {
    private Long bookingId;
    private CustomerInfo customer;
    private SlotInfo slot;
    private LocalDateTime bookingDate;
    private Integer numberOfPeople;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private String status;
    private String paymentStatus;
    private List<PassengerDetail> passengers;
    private PaymentInfo payment;
    private InvoiceInfo invoice;
}

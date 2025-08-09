package com.traveltour.traveltour2.dto.booking.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotBlank(message = "Payment method is required")
    @Pattern(regexp = "^(VNPAY|MOMO|BANK_TRANSFER|CASH)$", message = "Invalid payment method")
    private String method;

    private String note;
}

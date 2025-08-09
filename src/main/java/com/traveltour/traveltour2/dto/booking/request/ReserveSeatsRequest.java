package com.traveltour.traveltour2.dto.booking.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReserveSeatsRequest {

    @NotNull(message = "Slot ID is required")
    private Long slotId;

    @NotNull(message = "Number of people is required")
    @Min(value = 1, message = "At least 1 person required")
    private Integer numberOfPeople;

    @Size(max = 50, message = "Promotion code too long")
    private String promotionCode;
}

package com.traveltour.traveltour2.dto.booking.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePassengerRequest {

    @NotEmpty(message = "Passenger list cannot be empty")
    @Valid
    private List<PassengerInfo> passengers;
}

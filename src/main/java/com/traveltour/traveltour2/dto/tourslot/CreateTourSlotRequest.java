package com.traveltour.traveltour2.dto.tourslot;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateTourSlotRequest {
    @NotNull(message = "Tour ID is required")
    private Long tourId;

    private Long assignedGuideId;

    @NotNull(message = "Start date/time is required")
    private LocalDateTime startDateTime;

    @NotNull(message = "End date/time is required")
    private LocalDateTime endDateTime;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "At least 1 seat required")
    private Integer totalSeats;
}

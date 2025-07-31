package com.traveltour.traveltour2.dto.tour.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UpdateTourRequest {

    @Size(min = 3, max = 200, message = "Tour name must be between 3 and 200 characters")
    private String tourName;

    private Long categoryId;

    private Long destinationId;

    private Long departureLocationId;

    private Long managedByStaffId;

    private String description;

    @Positive(message = "Price must be positive")
    private BigDecimal price;

    @Positive(message = "Duration must be positive")
    private Integer duration;

    @Positive(message = "Max participant must be positive")
    private Integer maxParticipant;

    private LocalDate startDate;

    private LocalDate endDate;

    private String status;

    private String images; // JSON string

    private String itinerary;
}

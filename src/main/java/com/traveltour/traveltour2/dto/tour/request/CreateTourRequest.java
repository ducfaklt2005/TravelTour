package com.traveltour.traveltour2.dto.tour.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateTourRequest {

    @NotBlank(message = "Tour name is required")
    @Size(min = 3, max = 200, message = "Tour name must be between 3 and 200 characters")
    private String tourName;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotNull(message = "Destination ID is required")
    private Long destinationId;

    @NotNull(message = "Departure location ID is required")
    private Long departureLocationId;

    private Long managedByStaffId;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be positive")
    private Integer duration; // in days

    @NotNull(message = "Max participant is required")
    @Positive(message = "Max participant must be positive")
    private Integer maxParticipant;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    private String status = "AVAILABLE"; // AVAILABLE, FULL, CANCELLED, COMPLETED

    private String images; // JSON string

    private String itinerary;
}

package com.traveltour.traveltour2.dto.destination.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateDestinationRequest {

    @NotBlank(message = "Destination name is required")
    @Size(min = 3, max = 200, message = "Destination name must be between 3 and 200 characters")
    private String destinationName;

    @NotNull(message = "Location ID is required")
    private Long locationId;

    private String description;

    private String imageGallery; // JSON string

    private BigDecimal popularityScore = BigDecimal.ZERO;

    private String attractions; // JSON string
}

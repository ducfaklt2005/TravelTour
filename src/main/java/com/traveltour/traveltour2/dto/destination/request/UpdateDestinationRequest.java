package com.traveltour.traveltour2.dto.destination.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateDestinationRequest {

    @Size(min = 3, max = 200, message = "Destination name must be between 3 and 200 characters")
    private String destinationName;

    private Long locationId;

    private String description;

    private String imageGallery; // JSON string

    private BigDecimal popularityScore;

    private String attractions; // JSON string
}

package com.traveltour.traveltour2.dto.location.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateLocationRequest {

    @Size(min = 3, max = 200, message = "Location name must be between 3 and 200 characters")
    private String locationName;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    private String address;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String description;

    private String imageURL;
}

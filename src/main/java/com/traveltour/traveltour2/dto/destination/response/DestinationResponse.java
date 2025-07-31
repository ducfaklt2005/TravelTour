package com.traveltour.traveltour2.dto.destination.response;

import com.traveltour.traveltour2.dto.location.response.LocationResponse;
import com.traveltour.traveltour2.entity.Destination;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DestinationResponse {

    private Long id;
    private String destinationName;
    private LocationResponse location;
    private String description;
    private String imageGallery;
    private BigDecimal popularityScore;
    private String attractions;

    public static DestinationResponse fromEntity(Destination destination) {
        return DestinationResponse.builder()
                .id(destination.getId())
                .destinationName(destination.getDestinationName())
                .location(destination.getLocation() != null ?
                    LocationResponse.fromEntity(destination.getLocation()) : null)
                .description(destination.getDescription())
                .imageGallery(destination.getImageGallery())
                .popularityScore(destination.getPopularityScore())
                .attractions(destination.getAttractions())
                .build();
    }
}

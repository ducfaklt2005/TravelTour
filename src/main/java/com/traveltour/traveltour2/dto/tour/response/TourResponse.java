package com.traveltour.traveltour2.dto.tour.response;

import com.traveltour.traveltour2.dto.category.response.CategoryResponse;
import com.traveltour.traveltour2.dto.destination.response.DestinationResponse;
import com.traveltour.traveltour2.dto.location.response.LocationResponse;
import com.traveltour.traveltour2.entity.Tour;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TourResponse {

    private Long id;
    private String tourName;
    private CategoryResponse category;
    private DestinationResponse destination;
    private LocationResponse departureLocation;
    private Long managedByStaffId;
    private String managedByStaffName;
    private String description;
    private BigDecimal price;
    private Integer duration;
    private Integer maxParticipant;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String images;
    private String itinerary;

    public static TourResponse fromEntity(Tour tour) {
        return TourResponse.builder()
                .id(tour.getId())
                .tourName(tour.getTourName())
                .category(tour.getCategory() != null ?
                    CategoryResponse.fromEntity(tour.getCategory()) : null)
                .destination(tour.getDestination() != null ?
                    DestinationResponse.fromEntity(tour.getDestination()) : null)
                .departureLocation(tour.getDepartureLocation() != null ?
                    LocationResponse.fromEntity(tour.getDepartureLocation()) : null)
                .managedByStaffId(tour.getManagedByStaff() != null ?
                    tour.getManagedByStaff().getId() : null)
                .managedByStaffName(tour.getManagedByStaff() != null ?
                    tour.getManagedByStaff().getFullName() : null)
                .description(tour.getDescription())
                .price(tour.getPrice())
                .duration(tour.getDuration())
                .maxParticipant(tour.getMaxParticipant())
                .startDate(tour.getStartDate() != null ? tour.getStartDate().toLocalDate() : null)
                .endDate(tour.getEndDate() != null ? tour.getEndDate().toLocalDate() : null)
                .status(tour.getStatus())
                .images(tour.getImages())
                .itinerary(tour.getItinerary())
                .build();
    }
}

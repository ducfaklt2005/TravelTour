package com.traveltour.traveltour2.dto.tourslot;

import com.traveltour.traveltour2.entity.TourSlot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourSlotResponse {
    private Long id;
    private Long tourId;
    private String tourName;
    private Long assignedGuideId;
    private String assignedGuideName;
    private String assignedGuidePhone;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Integer availableSeats;
    private Integer bookedSeats;
    private Integer totalSeats;
    private String status;

    public static TourSlotResponse fromEntity(TourSlot slot) {
        int available = slot.getAvailableSeats() != null ? slot.getAvailableSeats() : 0;
        int booked = slot.getBookedSeats() != null ? slot.getBookedSeats() : 0;
        return TourSlotResponse.builder()
                .id(slot.getId())
                .tourId(slot.getTour().getId())
                .tourName(slot.getTour().getTourName())
                .assignedGuideId(slot.getAssignedGuide().getId())
                .assignedGuideName(slot.getAssignedGuide().getFullName())
                .assignedGuidePhone(slot.getAssignedGuide().getPhoneNumber())
                .startDateTime(slot.getStartDateTime())
                .endDateTime(slot.getEndDateTime())
                .availableSeats(available)
                .bookedSeats(booked)
                .totalSeats(available + booked)
                .status(slot.getStatus())
                .build();
    }
}

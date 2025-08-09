package com.traveltour.traveltour2.dto.booking.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotInfo {
    private Long slotId;
    private TourBasicInfo tour;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private GuideInfo guide;
}

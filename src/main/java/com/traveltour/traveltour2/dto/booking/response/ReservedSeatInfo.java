package com.traveltour.traveltour2.dto.booking.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservedSeatInfo {
    private Long seatId;
    private String seatCode;
    private Integer seatNumber;
    private Long detailId;
}

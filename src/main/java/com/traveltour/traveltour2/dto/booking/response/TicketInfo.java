package com.traveltour.traveltour2.dto.booking.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketInfo {
    private Long ticketId;
    private String ticketNumber;
    private String qrCode;
    private String status;
}

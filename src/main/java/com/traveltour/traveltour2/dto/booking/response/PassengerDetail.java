package com.traveltour.traveltour2.dto.booking.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassengerDetail {
    private Long detailId;
    private String participantName;
    private String participantEmail;
    private String participantPhone;
    private Integer age;
    private String gender;
    private String specialRequest;
    private SeatInfo seat;
    private TicketInfo ticket;
}

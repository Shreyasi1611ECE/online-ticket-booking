package com.tickethub.bookingservice.dto;

import com.tickethub.bookingservice.entity.SeatType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SeatResponseDTO {

    private Long id;
    private Long venueId;
    private String seatNumber;
    private String rowNumber;
    private SeatType seatType;
}
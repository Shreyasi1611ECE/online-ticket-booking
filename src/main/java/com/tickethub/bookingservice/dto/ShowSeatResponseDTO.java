package com.tickethub.bookingservice.dto;

import com.tickethub.bookingservice.entity.ShowSeatStatus;
import com.tickethub.bookingservice.entity.SeatType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class ShowSeatResponseDTO {

    private Long id;
    private Long showId;
    private Long seatId;

    private String seatNumber;
    private String rowNumber;
    private SeatType seatType;

    private ShowSeatStatus status;
    private BigDecimal price;
    private LocalDateTime holdExpiresAt;
}
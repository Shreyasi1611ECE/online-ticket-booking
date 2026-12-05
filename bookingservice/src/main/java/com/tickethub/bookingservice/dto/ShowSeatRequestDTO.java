package com.tickethub.bookingservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShowSeatRequestDTO {

    @NotNull(message = "Seat ID is required")
    private Long seatId;
}
package com.tickethub.bookingservice.dto;

import com.tickethub.bookingservice.entity.SeatType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SeatRequestDTO {

    @NotBlank(message = "Seat number is required")
    private String seatNumber;

    @NotBlank(message = "Row number is required")
    private String rowNumber;

    @NotNull(message = "Seat type is required")
    private SeatType seatType;
}
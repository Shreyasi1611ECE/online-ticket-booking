package com.tickethub.bookingservice.controller;

import com.tickethub.bookingservice.dto.ApiResponse;
import com.tickethub.bookingservice.dto.SeatRequestDTO;
import com.tickethub.bookingservice.dto.SeatResponseDTO;
import com.tickethub.bookingservice.service.SeatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venues/{venueId}/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SeatResponseDTO>> createSeat(
            @PathVariable Long venueId,
            @Valid @RequestBody SeatRequestDTO request) {

        ApiResponse<SeatResponseDTO> response =
                seatService.createSeat(venueId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<SeatResponseDTO>>>
    getSeatsByVenue(@PathVariable Long venueId) {

        ApiResponse<List<SeatResponseDTO>> response =
                seatService.getSeatsByVenue(venueId);

        return ResponseEntity.ok(response);
    }
}
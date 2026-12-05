package com.tickethub.bookingservice.controller;

import com.tickethub.bookingservice.dto.ShowSeatResponseDTO;
import com.tickethub.bookingservice.exception.ResourceNotFoundException;
import com.tickethub.bookingservice.service.ShowSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows/{showId}")
public class ShowSeatController {

    private final ShowSeatService showSeatService;

    public ShowSeatController(ShowSeatService showSeatService) {
        this.showSeatService = showSeatService;
    }

    @PostMapping("/seat-inventory")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ShowSeatResponseDTO>> generateInventory(
            @PathVariable Long showId)
            throws ResourceNotFoundException {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(showSeatService.generateInventory(showId));
    }

    @GetMapping("/seats")
    public ResponseEntity<List<ShowSeatResponseDTO>> getSeatsForShow(
            @PathVariable Long showId)
            throws ResourceNotFoundException {

        return ResponseEntity.ok(
                showSeatService.getSeatsForShow(showId));
    }

    @GetMapping("/seats/available")
    public ResponseEntity<List<ShowSeatResponseDTO>> getAvailableSeats(
            @PathVariable Long showId)
            throws ResourceNotFoundException {

        return ResponseEntity.ok(
                showSeatService.getAvailableSeats(showId));
    }
}
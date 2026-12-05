package com.tickethub.bookingservice.controller;

import com.tickethub.bookingservice.dto.ApiResponse;
import com.tickethub.bookingservice.dto.VenueRequestDTO;
import com.tickethub.bookingservice.dto.VenueResponseDTO;
import com.tickethub.bookingservice.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venues")
public class VenueController {

    private final VenueService venueService;

    public VenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VenueResponseDTO>> createVenue(
            @Valid @RequestBody VenueRequestDTO request) {

        ApiResponse<VenueResponseDTO> response =
                venueService.createVenue(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VenueResponseDTO>> getVenueById(
            @PathVariable Long id) {

        ApiResponse<VenueResponseDTO> response =
                venueService.getVenueById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VenueResponseDTO>>> getAllVenues() {

        ApiResponse<List<VenueResponseDTO>> response =
                venueService.getAllVenues();

        return ResponseEntity.ok(response);
    }
}

package com.tickethub.bookingservice.controller;

import com.tickethub.bookingservice.dto.BookingRequestDTO;
import com.tickethub.bookingservice.dto.BookingResponseDTO;
import com.tickethub.bookingservice.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // Create a new booking
    @PostMapping
    public ResponseEntity<BookingResponseDTO> createBooking(
            @Valid @RequestBody BookingRequestDTO requestDTO) {

        BookingResponseDTO response =
                bookingService.createBooking(requestDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get booking details by booking ID
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponseDTO> getBookingById(
            @PathVariable Long bookingId) {

        BookingResponseDTO response =
                bookingService.getBookingById(bookingId);

        return ResponseEntity.ok(response);
    }
}

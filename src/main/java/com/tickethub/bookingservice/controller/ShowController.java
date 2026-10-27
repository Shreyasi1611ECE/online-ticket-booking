
package com.tickethub.bookingservice.controller;

import com.tickethub.bookingservice.dto.ShowRequestDTO;
import com.tickethub.bookingservice.dto.ShowResponseDTO;
import com.tickethub.bookingservice.entity.ShowStatus;
import com.tickethub.bookingservice.service.ShowService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @PostMapping
    public ResponseEntity<ShowResponseDTO> createShow(
            @Valid @RequestBody ShowRequestDTO request) {

        ShowResponseDTO response = showService.createShow(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{showId}")
    public ResponseEntity<ShowResponseDTO> getShowById(
            @PathVariable Long showId) {
        return ResponseEntity.ok(showService.getShowById(showId));
    }

    @GetMapping
    public ResponseEntity<Page<ShowResponseDTO>> searchShows(
            @RequestParam(required = false) Long eventId,
            @RequestParam(required = false) Long venueId,
            @RequestParam(required = false) ShowStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        return ResponseEntity.ok(showService.searchShows(
                eventId, venueId, status, from, to,
                page, size, sortBy, direction));
    }

}

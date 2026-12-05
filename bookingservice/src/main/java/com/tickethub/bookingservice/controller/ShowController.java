
package com.tickethub.bookingservice.controller;

import com.tickethub.bookingservice.dto.ShowRequestDTO;
import com.tickethub.bookingservice.dto.ShowResponseDTO;
import com.tickethub.bookingservice.dto.ShowWithSeatsResponseDTO;
import com.tickethub.bookingservice.entity.ShowStatus;
import com.tickethub.bookingservice.service.ShowService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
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
    @GetMapping("/search")
    public ResponseEntity<Page<ShowWithSeatsResponseDTO>> searchShows(

            @RequestParam(required = false) String eventTitle,

            @RequestParam(required = false) String venueName,

            @RequestParam(required = false) String city,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startFrom,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTo,

            @RequestParam(required = false) BigDecimal minPrice,

            @RequestParam(required = false) BigDecimal maxPrice,

            @RequestParam(required = false) ShowStatus status,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "startTime") String sortBy,

            @RequestParam(defaultValue = "ASC") String direction
    ) {

        Page<ShowWithSeatsResponseDTO> response =
                showService.searchShows(
                        eventTitle,
                        venueName,
                        city,
                        startFrom,
                        startTo,
                        minPrice,
                        maxPrice,
                        status,
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(response);
    }


}

package com.tickethub.bookingservice.controller;

import com.tickethub.bookingservice.dto.ApiResponse;
import com.tickethub.bookingservice.dto.EventRequestDTO;
import com.tickethub.bookingservice.dto.EventResponseDTO;
import com.tickethub.bookingservice.entity.Event;
import com.tickethub.bookingservice.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Event>> createEvent(
            @Valid @RequestBody EventRequestDTO request) {

        ApiResponse<Event> response = eventService.createEvent(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponseDTO>> getEventById(
            @PathVariable Long id) {

        ApiResponse<EventResponseDTO> response =
                eventService.getEventById(id);

        return ResponseEntity.ok(response);
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<EventResponseDTO>>> getAllEvents() {

        ApiResponse<List<EventResponseDTO>> response =
                eventService.getAllEvents();

        return ResponseEntity.ok(response);
    }
}
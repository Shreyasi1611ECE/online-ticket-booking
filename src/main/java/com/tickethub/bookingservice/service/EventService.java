package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.dto.ApiResponse;
import com.tickethub.bookingservice.dto.EventRequestDTO;
import com.tickethub.bookingservice.dto.EventResponseDTO;
import com.tickethub.bookingservice.entity.Event;
import com.tickethub.bookingservice.entity.EventStatus;
import com.tickethub.bookingservice.exception.DuplicateEventException;
import com.tickethub.bookingservice.exception.ResourceNotFoundException;
import com.tickethub.bookingservice.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public ApiResponse<Event> createEvent(EventRequestDTO request) {
        // Business validation
        if (eventRepository.existsByTitle(request.getTitle())) {
            throw new DuplicateEventException(
                    "Event already exists with title: " + request.getTitle()
            );
        }

        Event event = mapToEntity(request);
        Event savedEvent=eventRepository.save(event);
        return new ApiResponse<>(
                true,
                "Event created successfully",
                savedEvent
        );
    }
    public ApiResponse<EventResponseDTO> getEventById(Long id) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Event not found with id: " + id
                        )
                );

        EventResponseDTO response = mapToResponse(event);

        return new ApiResponse<>(
                true,
                "Event fetched successfully",
                response
        );
    }
    public ApiResponse<List<EventResponseDTO>> getAllEvents() {

        List<EventResponseDTO> events = eventRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();

        return new ApiResponse<>(
                true,
                "Events fetched successfully",
                events
        );
    }
    private Event mapToEntity(EventRequestDTO request) {

        Event event = new Event();

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setEventType(request.getEventType());
        event.setLanguage(request.getLanguage());
        event.setDuration(request.getDuration());
        event.setCategory(request.getCategory());
        event.setStatus(EventStatus.ACTIVE);

        return event;
    }
    private EventResponseDTO mapToResponse(Event event) {

        EventResponseDTO response = new EventResponseDTO();

        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setEventType(event.getEventType());
        response.setLanguage(event.getLanguage());
        response.setDuration(event.getDuration());
        response.setCategory(event.getCategory());
        response.setStatus(event.getStatus());
        response.setCreatedAt(event.getCreatedAt());
        response.setUpdatedAt(event.getUpdatedAt());
        return response;
    }
}
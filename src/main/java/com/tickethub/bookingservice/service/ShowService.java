
package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.entity.ShowStatus;
import com.tickethub.bookingservice.dto.ShowRequestDTO;
import com.tickethub.bookingservice.dto.ShowResponseDTO;
import com.tickethub.bookingservice.entity.Event;
import com.tickethub.bookingservice.entity.Show;
import com.tickethub.bookingservice.entity.Venue;
import com.tickethub.bookingservice.exception.ResourceNotFoundException;
import com.tickethub.bookingservice.repository.EventRepository;
import com.tickethub.bookingservice.repository.ShowRepository;
import com.tickethub.bookingservice.repository.ShowSpecifications;
import com.tickethub.bookingservice.repository.VenueRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDateTime;

@Service
public class ShowService {

    private final ShowRepository showRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;

    public ShowService(
            ShowRepository showRepository,
            EventRepository eventRepository,
            VenueRepository venueRepository) {
        this.showRepository = showRepository;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
    }

    @Transactional
    public ShowResponseDTO createShow(ShowRequestDTO request) {

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Event not found with id: " + request.getEventId()));

        Venue venue = venueRepository.findById(request.getVenueId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Venue not found with id: " + request.getVenueId()));
        boolean overlappingShow =
                showRepository
                        .existsByVenue_IdAndStartTimeLessThanAndEndTimeGreaterThan(
                                venue.getId(),
                                request.getEndTime(),
                                request.getStartTime()
                        );

        if (overlappingShow) {
            throw new IllegalArgumentException(
                    "Venue already has a show scheduled during this time"
            );
        }

        Show show = new Show();
        show.setEvent(event);
        show.setVenue(venue);
        show.setStartTime(request.getStartTime());
        show.setEndTime(request.getEndTime());
        show.setBasePrice(request.getBasePrice());
        show.setStatus(request.getStatus());

        Show savedShow = showRepository.save(show);

        return mapToResponse(savedShow);
    }

    @Transactional(readOnly = true)
    public ShowResponseDTO getShowById(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Show not found with id: " + showId));

        return mapToResponse(show);
    }
    @Transactional(readOnly = true)
    public Page<ShowResponseDTO> searchShows(
            Long eventId,
            Long venueId,
            ShowStatus status,
            LocalDateTime from,
            LocalDateTime to,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException("Page must be zero or greater");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Size must be between 1 and 100");
        }

        if (from != null && to != null && !from.isBefore(to)) {
            throw new IllegalArgumentException(
                    "'from' must be earlier than 'to'");
        }

        if (eventId != null && !eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException(
                    "Event not found with id: " + eventId);
        }

        if (venueId != null && !venueRepository.existsById(venueId)) {
            throw new ResourceNotFoundException(
                    "Venue not found with id: " + venueId);
        }

        // Whitelist sortable fields to prevent invalid property names.
        if (!List.of("startTime", "endTime", "basePrice", "id")
                .contains(sortBy)) {
            throw new IllegalArgumentException("Unsupported sort field: " + sortBy);
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Direction must be ASC or DESC");
        }

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(sortDirection, sortBy));

        Specification<Show> spec = Specification
                .where(ShowSpecifications.hasEventId(eventId))
                .and(ShowSpecifications.hasVenueId(venueId))
                .and(ShowSpecifications.hasStatus(status))
                .and(ShowSpecifications.startsAfterOrAt(from))
                .and(ShowSpecifications.startsBefore(to));

        Page<Show> shows = showRepository.findAll(spec, pageable);

        return shows.map(this::mapToResponse);
    }
    private ShowResponseDTO mapToResponse(Show show) {

        ShowResponseDTO response = new ShowResponseDTO();

        response.setId(show.getId());
        response.setEventId(show.getEvent().getId());
        response.setEventTitle(show.getEvent().getTitle());
        response.setVenueId(show.getVenue().getId());
        response.setVenueName(show.getVenue().getName());
        response.setStartTime(show.getStartTime());
        response.setEndTime(show.getEndTime());
        response.setBasePrice(show.getBasePrice());
        response.setStatus(show.getStatus());

        return response;
    }
}

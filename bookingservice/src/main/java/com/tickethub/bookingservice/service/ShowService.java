
package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.dto.ShowRequestDTO;
import com.tickethub.bookingservice.dto.ShowResponseDTO;
import com.tickethub.bookingservice.dto.ShowWithSeatsResponseDTO;
import com.tickethub.bookingservice.dto.ShowSeatResponseDTO;

import com.tickethub.bookingservice.entity.Event;
import com.tickethub.bookingservice.entity.Show;
import com.tickethub.bookingservice.entity.ShowSeat;
import com.tickethub.bookingservice.entity.ShowStatus;
import com.tickethub.bookingservice.entity.Venue;

import com.tickethub.bookingservice.exception.ResourceNotFoundException;

import com.tickethub.bookingservice.repository.EventRepository;
import com.tickethub.bookingservice.repository.ShowRepository;
import com.tickethub.bookingservice.repository.ShowSeatRepository;
import com.tickethub.bookingservice.repository.VenueRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ShowService {

    private final ShowRepository showRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final ShowSeatRepository showSeatRepository;

    public ShowService(
            ShowRepository showRepository,
            EventRepository eventRepository,
            VenueRepository venueRepository,
            ShowSeatRepository showSeatRepository) {

        this.showRepository = showRepository;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.showSeatRepository = showSeatRepository;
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
    public Page<ShowWithSeatsResponseDTO> searchShows(
            String eventTitle,
            String venueName,
            String city,
            LocalDateTime startFrom,
            LocalDateTime startTo,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            ShowStatus status,
            int page,
            int size,
            String sortBy,
            String direction) {

        // Pagination validation
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be zero or greater");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and 100");
        }

        // Date range validation
        if (startFrom != null && startTo != null
                && startFrom.isAfter(startTo)) {
            throw new IllegalArgumentException(
                    "startFrom must be earlier than or equal to startTo");
        }

        // Price range validation
        if (minPrice != null && minPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be negative");
        }

        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Maximum price cannot be negative");
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "minPrice cannot be greater than maxPrice");
        }

        // Whitelist sortable fields
        if (!List.of("startTime", "endTime", "basePrice", "id")
                .contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Unsupported sort field: " + sortBy);
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Direction must be ASC or DESC");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        // Build dynamic search specification
        Specification<Show> spec = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            Join<Show, Event> eventJoin =
                    root.join("event", JoinType.INNER);

            Join<Show, Venue> venueJoin =
                    root.join("venue", JoinType.INNER);

            if (eventTitle != null && !eventTitle.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(eventJoin.get("title")),
                                "%" + eventTitle.trim().toLowerCase() + "%"
                        )
                );
            }

            if (venueName != null && !venueName.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(venueJoin.get("name")),
                                "%" + venueName.trim().toLowerCase() + "%"
                        )
                );
            }

            if (city != null && !city.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(venueJoin.get("city")),
                                "%" + city.trim().toLowerCase() + "%"
                        )
                );
            }

            if (startFrom != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("startTime"),
                                startFrom
                        )
                );
            }

            if (startTo != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("startTime"),
                                startTo
                        )
                );
            }

            if (minPrice != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("basePrice"),
                                minPrice
                        )
                );
            }

            if (maxPrice != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("basePrice"),
                                maxPrice
                        )
                );
            }

            if (status != null) {
                predicates.add(
                        cb.equal(root.get("status"), status)
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // Fetch the matching shows
        Page<Show> showPage = showRepository.findAll(spec, pageable);

        if (showPage.isEmpty()) {
            return showPage.map(show ->
                    mapToShowWithSeatsResponseDTO(show, List.of()));
        }

        // Collect show IDs from the current page
        List<Long> showIds = showPage.getContent()
                .stream()
                .map(Show::getId)
                .toList();

        // Fetch all seats for these shows in one query
        List<ShowSeat> showSeats =
                showSeatRepository.findByShow_IdIn(showIds);

        // Group seats by show ID
        Map<Long, List<ShowSeatResponseDTO>> seatsByShowId =
                showSeats.stream()
                        .collect(Collectors.groupingBy(
                                showSeat -> showSeat.getShow().getId(),
                                Collectors.mapping(
                                        this::mapToShowSeatResponseDTO,
                                        Collectors.toList()
                                )
                        ));

        // Map each show with its corresponding seats
        return showPage.map(show ->
                mapToShowWithSeatsResponseDTO(
                        show,
                        seatsByShowId.getOrDefault(show.getId(), List.of())
                )
        );
    }

    private ShowSeatResponseDTO mapToShowSeatResponseDTO(ShowSeat showSeat) {

        ShowSeatResponseDTO response = new ShowSeatResponseDTO();

        response.setId(showSeat.getId());
        response.setShowId(showSeat.getShow().getId());
        response.setSeatId(showSeat.getSeat().getId());
        response.setSeatNumber(showSeat.getSeat().getSeatNumber());
        response.setRowNumber(showSeat.getSeat().getRowNumber());
        response.setSeatType(showSeat.getSeat().getSeatType());
        response.setStatus(showSeat.getStatus());
        response.setPrice(showSeat.getPrice());

        return response;
    }

    private ShowWithSeatsResponseDTO mapToShowWithSeatsResponseDTO(
            Show show,
            List<ShowSeatResponseDTO> seats) {

        ShowWithSeatsResponseDTO response =
                new ShowWithSeatsResponseDTO();

        response.setId(show.getId());
        response.setEventId(show.getEvent().getId());
        response.setEventTitle(show.getEvent().getTitle());
        response.setVenueId(show.getVenue().getId());
        response.setVenueName(show.getVenue().getName());
        response.setCity(show.getVenue().getCity());
        response.setStartTime(show.getStartTime());
        response.setEndTime(show.getEndTime());
        response.setBasePrice(show.getBasePrice());
        response.setStatus(show.getStatus());
        response.setSeats(seats);

        return response;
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

package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.dto.ApiResponse;
import com.tickethub.bookingservice.dto.SeatRequestDTO;
import com.tickethub.bookingservice.dto.SeatResponseDTO;
import com.tickethub.bookingservice.entity.Seat;
import com.tickethub.bookingservice.entity.Venue;
import com.tickethub.bookingservice.exception.DuplicateSeatException;
import com.tickethub.bookingservice.exception.ResourceNotFoundException;
import com.tickethub.bookingservice.repository.SeatRepository;
import com.tickethub.bookingservice.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final VenueRepository venueRepository;

    public SeatService(
            SeatRepository seatRepository,
            VenueRepository venueRepository) {
        this.seatRepository = seatRepository;
        this.venueRepository = venueRepository;
    }

    @Transactional
    public ApiResponse<SeatResponseDTO> createSeat(
            Long venueId,
            SeatRequestDTO request) {

        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Venue not found with id: " + venueId
                        )
                );
        if (seatRepository.existsByVenue_IdAndSeatNumber(
                venueId, request.getSeatNumber())) {

            throw new DuplicateSeatException(
                    "Seat " + request.getSeatNumber()
                            + " already exists in venue " + venueId
            );
        }
        Seat seat = mapToEntity(request, venue);

        Seat savedSeat = seatRepository.save(seat);

        SeatResponseDTO response = mapToResponse(savedSeat);

        return new ApiResponse<>(
                true,
                "Seat created successfully",
                response
        );
    }
    @Transactional(readOnly = true)
    public ApiResponse<List<SeatResponseDTO>> getSeatsByVenue(
            Long venueId) {

        venueRepository.findById(venueId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Venue not found with id: " + venueId
                        )
                );

        List<SeatResponseDTO> seats =
                seatRepository.findAllByVenue_Id(venueId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        return new ApiResponse<>(
                true,
                "Seats retrieved successfully",
                seats
        );
    }

    private Seat mapToEntity(SeatRequestDTO request, Venue venue) {

        Seat seat = new Seat();

        seat.setVenue(venue);
        seat.setSeatNumber(request.getSeatNumber());
        seat.setRowNumber(request.getRowNumber());
        seat.setSeatType(request.getSeatType());

        return seat;
    }

    private SeatResponseDTO mapToResponse(Seat seat) {

        SeatResponseDTO response = new SeatResponseDTO();

        response.setId(seat.getId());
        response.setVenueId(seat.getVenue().getId());
        response.setSeatNumber(seat.getSeatNumber());
        response.setRowNumber(seat.getRowNumber());
        response.setSeatType(seat.getSeatType());

        return response;
    }
}
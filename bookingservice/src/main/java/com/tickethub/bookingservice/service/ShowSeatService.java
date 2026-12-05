package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.dto.ShowSeatResponseDTO;
import com.tickethub.bookingservice.entity.Seat;
import com.tickethub.bookingservice.entity.Show;
import com.tickethub.bookingservice.entity.ShowSeat;
import com.tickethub.bookingservice.entity.ShowSeatStatus;
import com.tickethub.bookingservice.exception.ResourceNotFoundException;
import com.tickethub.bookingservice.repository.SeatRepository;
import com.tickethub.bookingservice.repository.ShowRepository;
import com.tickethub.bookingservice.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShowSeatService {

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;

    public ShowSeatService(
            ShowRepository showRepository,
            SeatRepository seatRepository,
            ShowSeatRepository showSeatRepository) {
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.showSeatRepository = showSeatRepository;
    }

    @Transactional
    public List<ShowSeatResponseDTO> generateInventory(Long showId)
            throws ResourceNotFoundException {

        Show show = showRepository.findById(showId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found with id: " + showId));

        // Idempotency for normal retries: don't regenerate existing inventory.
        if (showSeatRepository.existsByShow_Id(showId)) {
            return getSeatsForShow(showId);
        }

        List<Seat> venueSeats =
                seatRepository.findAllByVenue_Id(show.getVenue().getId());

        if (venueSeats.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot generate inventory because the venue has no seats");
        }

        List<ShowSeat> showSeats = venueSeats.stream()
                .map(seat -> {
                    ShowSeat showSeat = new ShowSeat();
                    showSeat.setShow(show);
                    showSeat.setSeat(seat);
                    showSeat.setPrice(show.getBasePrice());
                    showSeat.setStatus(ShowSeatStatus.AVAILABLE);
                    return showSeat;
                })
                .toList();

        List<ShowSeat> savedSeats =
                showSeatRepository.saveAll(showSeats);

        return savedSeats.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShowSeatResponseDTO> getSeatsForShow(Long showId)
            throws ResourceNotFoundException {

        if (!showRepository.existsById(showId)) {
            throw new ResourceNotFoundException(
                    "Show not found with id: " + showId);
        }

        return showSeatRepository.findAllByShow_Id(showId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShowSeatResponseDTO> getAvailableSeats(Long showId)
            throws ResourceNotFoundException {

        if (!showRepository.existsById(showId)) {
            throw new ResourceNotFoundException(
                    "Show not found with id: " + showId);
        }

        return showSeatRepository
                .findAllByShow_IdAndStatus(
                        showId, ShowSeatStatus.AVAILABLE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ShowSeatResponseDTO mapToResponse(ShowSeat showSeat) {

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
}
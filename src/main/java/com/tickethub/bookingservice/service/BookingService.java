package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.dto.BookingRequestDTO;
import com.tickethub.bookingservice.dto.BookingResponseDTO;
import com.tickethub.bookingservice.dto.BookedSeatResponseDTO;
import com.tickethub.bookingservice.entity.*;
import com.tickethub.bookingservice.exception.ResourceNotFoundException;
import com.tickethub.bookingservice.exception.SeatUnavailableException;
import com.tickethub.bookingservice.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    @Transactional
    public BookingResponseDTO createBooking(BookingRequestDTO request) {

        // 1. Validate duplicate seat IDs
        List<Long> seatIds = request.getShowSeatIds();
        Set<Long> uniqueSeatIds = new HashSet<>(seatIds);

        if (uniqueSeatIds.size() != seatIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate seats are not allowed");
        }

        // 2. Validate show
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found"));

        if (show.getStatus() != ShowStatus.SCHEDULED
                || !show.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "This show is not available for booking");
        }

        // 3. Fetch all requested seats belonging to this show
        List<ShowSeat> selectedSeats =
                showSeatRepository.findAllByIdInAndShow_Id(
                        seatIds, show.getId());

        if (selectedSeats.size() != seatIds.size()) {
            throw new IllegalArgumentException(
                    "One or more selected seats are invalid for this show");
        }

        // 4. Calculate amount on the backend
        BigDecimal totalAmount = selectedSeats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 5. Create pending booking
        LocalDateTime now = LocalDateTime.now();

        Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setShow(show);
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(now);
        booking.setExpiresAt(now.plusMinutes(5));
        booking.setTotalAmount(totalAmount);

        // Flush ensures booking ID is generated before holding seats
        booking = bookingRepository.saveAndFlush(booking);

        // 6. Atomically hold every selected seat
        for (ShowSeat seat : selectedSeats) {

            int updatedRows = showSeatRepository.holdSeat(
                    seat.getId(),
                    show.getId(),
                    booking.getId()
            );

            if (updatedRows != 1) {
                throw new SeatUnavailableException(
                        "Seat " + seat.getSeat().getSeatNumber()
                                + " is no longer available");
            }
        }

        // 7. Create BookingSeat records
        List<BookingSeat> bookingSeats = new ArrayList<>();

        for (ShowSeat seat : selectedSeats) {

            BookingSeat bookingSeat = new BookingSeat();
            bookingSeat.setBooking(booking);
            bookingSeat.setShowSeat(seat);
            bookingSeat.setPriceAtBooking(seat.getPrice());

            bookingSeats.add(bookingSeat);
            booking.getBookingSeats().add(bookingSeat);
        }

        bookingSeatRepository.saveAll(bookingSeats);

        // 8. Prepare response
        return mapToResponse(booking, selectedSeats);
    }

    @Transactional(readOnly = true)
    public BookingResponseDTO getBookingById(Long bookingId) {

        // 1. Fetch booking by booking ID
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        // 2. Fetch the seats associated with this booking
        List<ShowSeat> bookedSeats = booking.getBookingSeats()
                .stream()
                .map(BookingSeat::getShowSeat)
                .toList();

        // 3. Convert entity data into response DTO
        return mapToResponse(booking, bookedSeats);
    }

    private BookingResponseDTO mapToResponse(
            Booking booking, List<ShowSeat> selectedSeats) {

        BookingResponseDTO response = new BookingResponseDTO();

        response.setBookingId(booking.getId());
        response.setUserId(booking.getUserId());
        response.setShowId(booking.getShow().getId());
        response.setTotalAmount(booking.getTotalAmount());
        response.setStatus(booking.getStatus());
        response.setExpiresAt(booking.getExpiresAt());

        List<BookedSeatResponseDTO> seatResponses =
                selectedSeats.stream().map(seat -> {

                    BookedSeatResponseDTO dto =
                            new BookedSeatResponseDTO();

                    dto.setShowSeatId(seat.getId());
                    dto.setSeatNumber(
                            seat.getSeat().getSeatNumber());
                    dto.setPrice(seat.getPrice());

                    return dto;
                }).toList();

        response.setSeats(seatResponses);

        return response;
    }
}
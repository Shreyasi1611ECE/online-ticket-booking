
package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.dto.BookingRequestDTO;
import com.tickethub.bookingservice.dto.BookingResponseDTO;
import com.tickethub.bookingservice.entity.*;
import com.tickethub.bookingservice.exception.ResourceNotFoundException;
import com.tickethub.bookingservice.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingSeatRepository bookingSeatRepository;

    @Transactional
    public BookingResponseDTO createBooking(
            BookingRequestDTO request,
            Long authenticatedUserId) {

        // 1. Validate duplicate seat IDs.
        if (request.getShowSeatIds().stream().distinct().count()
                != request.getShowSeatIds().size()) {
            throw new IllegalArgumentException(
                    "Duplicate seat IDs are not allowed"
            );
        }

        // 2. Fetch and validate show.
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found"));

        // 3. Validate show status and schedule here.
        // Preserve your existing show validation logic.

        // 4. Fetch selected show seats and validate them.
        // Preserve your existing seat validation and amount calculation.
        // The totalAmount below represents your existing calculated amount.

        // 5. Create pending booking.
        Booking booking = new Booking();

        // Identity comes from authenticated JWT, NOT request body.
        booking.setUserId(authenticatedUserId);

        booking.setShow(show);
        booking.setStatus(BookingStatus.PENDING);

        // Use your existing calculated totalAmount.
        // booking.setTotalAmount(totalAmount);

        // Preserve your existing expiry logic.
        // booking.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        // 6. Save and flush before holding seats.
        Booking savedBooking = bookingRepository.saveAndFlush(booking);

        // 7. Hold seats atomically.
        // Preserve your existing holdSeat() query and validation.
        // If the operation fails, throw an exception so the transaction rolls back.

        // 8. Create BookingSeat records.
        // Preserve your existing BookingSeat creation logic.

        // 9. Return your existing response DTO mapping.
        return mapToBookingResponseDTO(savedBooking);
    }

    @Transactional(readOnly = true)
    public BookingResponseDTO getBookingById(
            Long bookingId,
            Long authenticatedUserId,
            boolean isAdmin) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        // ADMIN can access any booking.
        // CUSTOMER can access only their own booking.
        if (!isAdmin &&
                !booking.getUserId().equals(authenticatedUserId)) {

            throw new AccessDeniedException(
                    "You are not authorized to access this booking"
            );
        }

        return mapToBookingResponseDTO(booking);
    }

    private BookingResponseDTO mapToBookingResponseDTO(Booking booking) {
        // Replace with your existing response DTO mapping logic.
        throw new UnsupportedOperationException(
                "Use your existing BookingResponseDTO mapping here"
        );
    }
}

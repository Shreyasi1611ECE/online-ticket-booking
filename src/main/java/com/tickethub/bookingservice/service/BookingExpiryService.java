
package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.entity.BookingStatus;
import com.tickethub.bookingservice.repository.BookingRepository;
import com.tickethub.bookingservice.repository.ShowSeatRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingExpiryService {

    private final BookingRepository bookingRepository;
    private final ShowSeatRepository showSeatRepository;

    @Transactional
    public int processExpiredBookings() {

        List<Long> expiredBookingIds =
                bookingRepository.findExpiredBookingIds(
                        BookingStatus.PENDING
                );

        int processedCount = 0;

        for (Long bookingId : expiredBookingIds) {

            int updatedRows =
                    bookingRepository.expireBookingIfEligible(
                            bookingId,
                            BookingStatus.PENDING,
                            BookingStatus.EXPIRED
                    );

            // Release seats only if this booking was successfully expired
            if (updatedRows == 1) {

                showSeatRepository.releaseExpiredSeatsForBooking(
                        bookingId
                );

                processedCount++;
            }
        }

        return processedCount;
    }
}

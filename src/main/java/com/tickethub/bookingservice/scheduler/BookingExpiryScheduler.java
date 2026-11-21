
package com.tickethub.bookingservice.scheduler;

import com.tickethub.bookingservice.service.BookingExpiryService;

import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingExpiryScheduler {

    private final BookingExpiryService bookingExpiryService;

    @Scheduled(fixedDelay = 30000)
    public void expireBookings() {

        int count = bookingExpiryService.processExpiredBookings();

        if (count > 0) {
            System.out.println(
                    "Expired bookings processed: " + count
            );
        }
    }
}

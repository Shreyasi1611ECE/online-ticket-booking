
package com.tickethub.bookingservice.repository;

import com.tickethub.bookingservice.entity.Booking;
import com.tickethub.bookingservice.entity.BookingStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository
        extends JpaRepository<Booking, Long> {


    @Query("""
    SELECT b.id
    FROM Booking b
    WHERE b.status = :status
      AND b.expiresAt IS NOT NULL
      AND b.expiresAt <= CURRENT_TIMESTAMP
    """)
    List<Long> findExpiredBookingIds(
            @Param("status") BookingStatus status
    );

    @Modifying(flushAutomatically = true)
    @Query("""
    UPDATE Booking b
    SET b.status = :expiredStatus
    WHERE b.id = :bookingId
      AND b.status = :pendingStatus
      AND b.expiresAt <= CURRENT_TIMESTAMP
    """)
    int expireBookingIfEligible(
            @Param("bookingId") Long bookingId,
            @Param("pendingStatus") BookingStatus pendingStatus,
            @Param("expiredStatus") BookingStatus expiredStatus
    );


}

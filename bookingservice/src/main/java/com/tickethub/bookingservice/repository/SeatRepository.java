package com.tickethub.bookingservice.repository;

import com.tickethub.bookingservice.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    boolean existsByVenue_IdAndSeatNumber(
            Long venueId,
            String seatNumber
    );
    List<Seat> findAllByVenue_Id(Long venueId);
}
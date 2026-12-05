package com.tickethub.bookingservice.repository;

import com.tickethub.bookingservice.entity.Show;
import com.tickethub.bookingservice.entity.ShowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;

public interface ShowRepository extends
        JpaRepository<Show, Long>,
        JpaSpecificationExecutor<Show> {
    boolean existsByVenue_IdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long venueId,
            LocalDateTime newEndTime,
            LocalDateTime newStartTime
    );

}
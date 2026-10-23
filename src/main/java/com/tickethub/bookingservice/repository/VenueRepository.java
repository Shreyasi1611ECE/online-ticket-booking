package com.tickethub.bookingservice.repository;

import com.tickethub.bookingservice.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}
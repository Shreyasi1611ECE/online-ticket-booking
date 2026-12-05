package com.tickethub.bookingservice.repository;

import com.tickethub.bookingservice.entity.Event;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {

    boolean existsByTitle(String title);
}
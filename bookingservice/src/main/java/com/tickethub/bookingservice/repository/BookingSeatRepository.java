package com.tickethub.bookingservice.repository;

import com.tickethub.bookingservice.entity.BookingSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingSeatRepository
        extends JpaRepository<BookingSeat, Long> {

    List<BookingSeat> findAllByBooking_Id(Long bookingId);
}
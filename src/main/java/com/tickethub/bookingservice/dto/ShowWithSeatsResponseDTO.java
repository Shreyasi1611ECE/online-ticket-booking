
package com.tickethub.bookingservice.dto;

import com.tickethub.bookingservice.entity.ShowStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ShowWithSeatsResponseDTO {

    private Long id;
    private Long eventId;
    private String eventTitle;

    private Long venueId;
    private String venueName;
    private String city;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private BigDecimal basePrice;
    private ShowStatus status;

    private List<ShowSeatResponseDTO> seats;
}

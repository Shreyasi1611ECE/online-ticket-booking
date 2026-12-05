
package com.tickethub.bookingservice.dto;

import com.tickethub.bookingservice.entity.ShowStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class ShowRequestDTO {

    @NotNull(message = "Event ID is required")
    private Long eventId;

    @NotNull(message = "Venue ID is required")
    private Long venueId;

    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.00",
            inclusive = false,
            message = "Base price must be greater than zero")
    @Digits(integer = 8, fraction = 2,
            message = "Base price can have at most 8 integer digits and 2 decimal places")
    private BigDecimal basePrice;

    @NotNull(message = "Show status is required")
    private ShowStatus status;

    @AssertTrue(message = "End time must be after start time")
    public boolean isEndTimeValid() {
        if (startTime == null || endTime == null) {
            return true;
        }

        return endTime.isAfter(startTime);
    }
}

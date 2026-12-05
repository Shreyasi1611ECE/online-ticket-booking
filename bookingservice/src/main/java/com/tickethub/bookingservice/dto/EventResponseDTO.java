package com.tickethub.bookingservice.dto;

import com.tickethub.bookingservice.entity.EventStatus;
import com.tickethub.bookingservice.entity.EventType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class EventResponseDTO {
    private Long id;
    private String title;
    private String description;
    private EventType eventType;
    private String language;
    private Integer duration;
    private String category;
    private EventStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
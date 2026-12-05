package com.tickethub.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
public class ErrorResponse {

    private boolean success;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private Map<String, String> errors;
}
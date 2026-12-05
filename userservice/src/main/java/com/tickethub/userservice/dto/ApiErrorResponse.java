
package com.tickethub.userservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
public class ApiErrorResponse {

    private boolean success;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private Map<String, String> errors;
}

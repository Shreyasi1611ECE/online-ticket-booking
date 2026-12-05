
package com.tickethub.userservice.dto;

import com.tickethub.userservice.entity.Role;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LoginResponseDTO {

    private String accessToken;
    private String tokenType;
    private LocalDateTime expiresAt;

    private Long userId;
    private String name;
    private String email;
    private Role role;
}

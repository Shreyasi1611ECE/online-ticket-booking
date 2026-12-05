
package com.tickethub.userservice.dto;

import com.tickethub.userservice.entity.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationResponseDTO {

    private Long userId;
    private String name;
    private String email;
    private Role role;
    private String message;
}


package com.tickethub.userservice.controller;

import com.tickethub.userservice.dto.UserRegistrationRequestDTO;
import com.tickethub.userservice.dto.UserRegistrationResponseDTO;
import com.tickethub.userservice.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tickethub.userservice.dto.LoginRequestDTO;
import com.tickethub.userservice.dto.LoginResponseDTO;
import com.tickethub.userservice.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserRegistrationResponseDTO> registerUser(
            @Valid @RequestBody UserRegistrationRequestDTO request) {

        UserRegistrationResponseDTO response =
                userService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> loginUser(
            @Valid @RequestBody LoginRequestDTO request) {

        LoginResponseDTO response = authService.login(request);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(
            org.springframework.security.core.Authentication authentication) {

        return ResponseEntity.ok(
                java.util.Map.of(
                        "userId", authentication.getPrincipal(),
                        "authorities", authentication.getAuthorities()
                )
        );
    }
}


package com.tickethub.userservice.service;

import com.tickethub.userservice.dto.UserRegistrationRequestDTO;
import com.tickethub.userservice.dto.UserRegistrationResponseDTO;
import com.tickethub.userservice.entity.Role;
import com.tickethub.userservice.entity.User;
import com.tickethub.userservice.exception.DuplicateEmailException;
import com.tickethub.userservice.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserRegistrationResponseDTO registerUser(
            UserRegistrationRequestDTO request) {

        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException(
                    "An account with this email already exists");
        }

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        UserRegistrationResponseDTO response =
                new UserRegistrationResponseDTO();

        response.setUserId(savedUser.getId());
        response.setName(savedUser.getName());
        response.setEmail(savedUser.getEmail());
        response.setRole(savedUser.getRole());
        response.setMessage("User registered successfully");

        return response;
    }
}

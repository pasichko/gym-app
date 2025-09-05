package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.rest.ChangePasswordDto;
import com.epam.gymapp.dto.rest.LoginDto;
import com.epam.gymapp.entity.User;
import com.epam.gymapp.exception.BadCredentialsException;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.UserRepository;
import com.epam.gymapp.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Transactional
    @Override
    public void changePassword(ChangePasswordDto dto) {
        log.info("Attempting to change password for user: {}", dto.getUsername());

        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> {
                    log.warn("User not found: {}", dto.getUsername());
                    return new UserNotFoundException(dto.getUsername());
                });

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            log.warn("Incorrect old password provided for user: {}", dto.getUsername());
            throw new BadCredentialsException();
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        log.info("Password changed successfully for user: {}", dto.getUsername());
    }

    @Override
    public void loginUser(LoginDto dto) {
        log.info("Attempting login for user: {}", dto.getUsername());

        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> {
                    log.warn("Login failed. User not found: {}", dto.getUsername());
                    return new UserNotFoundException(dto.getUsername());
                });

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            log.warn("Login failed. Invalid password for user: {}", dto.getUsername());
            throw new BadCredentialsException();
        }

        log.info("User logged in successfully: {}", dto.getUsername());
    }

    @Override
    public void authenticate(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
    }

    public Authentication authenticateUser(String username, String password) {
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
    }
}
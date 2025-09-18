package com.epam.gymapp.service.impl;

import com.epam.gymapp.entity.User;
import com.epam.gymapp.exception.BadCredentialsException;
import com.epam.gymapp.repo.UserRepository;
import com.epam.gymapp.dto.rest.ChangePasswordDto;
import com.epam.gymapp.dto.rest.LoginDto;
import com.epam.gymapp.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authServiceImpl;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testChangePassword_Success() {
        ChangePasswordDto dto = new ChangePasswordDto("user1", "oldPass", "newPass");
        User user = new User();
        user.setUsername("user1");
        user.setPassword("hashedOldPass");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "hashedOldPass")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("hashedNewPass");

        authServiceImpl.changePassword(dto);

        assertEquals("hashedNewPass", user.getPassword());
        verify(userRepository, times(1)).findByUsername("user1");
    }

    @Test
    void testChangePassword_UserNotFound() {
        ChangePasswordDto dto = new ChangePasswordDto("nonexistent", "old", "new");
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authServiceImpl.changePassword(dto));
        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    void testChangePassword_WrongOldPassword() {
        ChangePasswordDto dto = new ChangePasswordDto("user1", "wrongOld", "newPass");
        User user = new User();
        user.setUsername("user1");
        user.setPassword("hashedOldPass");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongOld", "hashedOldPass")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authServiceImpl.changePassword(dto));
    }

    @Test
    void testLoginUser_Success() {
        LoginDto dto = new LoginDto("user1", "password");
        User user = new User();
        user.setUsername("user1");
        user.setPassword("hashedPass");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashedPass")).thenReturn(true);

        assertDoesNotThrow(() -> authServiceImpl.loginUser(dto));
        verify(userRepository).findByUsername("user1");
    }

    @Test
    void testLoginUser_UserNotFound() {
        LoginDto dto = new LoginDto("ghost", "pass");
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authServiceImpl.loginUser(dto));
    }

    @Test
    void testLoginUser_InvalidPassword() {
        LoginDto dto = new LoginDto("user1", "wrongPass");
        User user = new User();
        user.setUsername("user1");
        user.setPassword("hashedPass");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPass", "hashedPass")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authServiceImpl.loginUser(dto));
    }

    @Test
    void testAuthenticateUser_CallsAuthenticationManager() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(org.springframework.security.core.Authentication.class));

        assertNotNull(authServiceImpl.authenticateUser("user1", "password"));
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}

package com.epam.trainerworkload.controller;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.service.WorkloadService;
import com.epam.trainerworkload.util.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class WorkloadControllerTest {
    private WorkloadService workloadService;
    private JwtUtils jwtUtils;
    private UserDetailsService userDetailsService;
    private WorkloadController controller;

    @BeforeEach
    void setUp() {
        workloadService = mock(WorkloadService.class);
        jwtUtils = mock(JwtUtils.class);
        userDetailsService = mock(UserDetailsService.class);

        controller = new WorkloadController(workloadService, jwtUtils, userDetailsService);
    }

    @Test
    void handleWorkload_validToken_shouldReturnOk() {
        WorkloadRequest request = new WorkloadRequest();
        String token = "Bearer valid-token";
        String username = "user";

        UserDetails userDetails = mock(UserDetails.class);

        when(jwtUtils.extractUsername("valid-token")).thenReturn(username);
        when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
        when(jwtUtils.validateToken("valid-token", userDetails)).thenReturn(true);

        ResponseEntity<Void> response = controller.handleWorkload(request, token);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(workloadService, times(1)).updateWorkload(request);
    }

    @Test
    void handleWorkload_invalidToken_shouldReturnForbidden() {
        WorkloadRequest request = new WorkloadRequest();
        String token = "Bearer invalid-token";
        String username = "user";

        UserDetails userDetails = mock(UserDetails.class);

        when(jwtUtils.extractUsername("invalid-token")).thenReturn(username);
        when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
        when(jwtUtils.validateToken("invalid-token", userDetails)).thenReturn(false);

        ResponseEntity<Void> response = controller.handleWorkload(request, token);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(workloadService, never()).updateWorkload(request);
    }

    @Test
    void handleWorkload_exceptionDuringProcessing_shouldReturnForbidden() {
        WorkloadRequest request = new WorkloadRequest();
        String token = "Bearer any-token";

        when(jwtUtils.extractUsername(anyString())).thenThrow(new RuntimeException("JWT error"));

        ResponseEntity<Void> response = controller.handleWorkload(request, token);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(workloadService, never()).updateWorkload(request);
    }
}
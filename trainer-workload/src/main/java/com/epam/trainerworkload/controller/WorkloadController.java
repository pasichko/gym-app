package com.epam.trainerworkload.controller;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.service.WorkloadService;
import com.epam.trainerworkload.util.JwtUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workload")
@Slf4j
public class WorkloadController {
    private final WorkloadService workloadService;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    public WorkloadController(WorkloadService workloadService,
                              JwtUtils jwtUtils,
                              UserDetailsService userDetailsService) {
        this.workloadService = workloadService;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping
    public ResponseEntity<Void> handleWorkload(@Valid @RequestBody WorkloadRequest request,
                                               @RequestHeader("Authorization") String bearerToken) {
        log.info("Received Authorization token: {}", bearerToken);

        try {
            String token = bearerToken.replace("Bearer ", "");
            String username = jwtUtils.extractUsername(token);
            log.info("Extracted username from token: {}", username);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (!jwtUtils.validateToken(token, userDetails)) {
                log.warn("Invalid JWT token");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            log.info("Valid JWT token for user: {}", username);

            workloadService.updateWorkload(request);
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            log.error("Error processing JWT token", e);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }
}
package com.epam.gymapp.filter;

import com.epam.gymapp.service.impl.JwtBlackListServiceImpl;
import com.epam.gymapp.util.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {
    private final UserDetailsService userDetailsService;
    private final JwtBlackListServiceImpl jwtBlackListService;
    private final JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getServletPath();
        log.info("Incoming request: {} {}", request.getMethod(), path);

        if (path.equals("/api/v1/auth/login") || path.startsWith("/api/v1/auth/registration")) {
            log.info("Public endpoint, skipping JWT filter: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        log.info("Authorization header: {}", authHeader);

        String username = null;
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            if (jwtBlackListService.isBlacklisted(jwt)) {
                log.warn("Token is blacklisted: {}", jwt);
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token is invalid");
                return;
            }
            try {
                username = jwtUtils.extractUsername(jwt);
                log.info("JWT extracted username: {}", username);
            } catch (Exception e) {
                log.warn("JWT token extraction failed: {}", e.getMessage());
            }
        } else {
            log.info("No Bearer token found in Authorization header");
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            if (jwtUtils.validateToken(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.info("User authenticated: {}", username);
            } else {
                log.warn("JWT token is invalid for username: {}", username);
            }
        }
        filterChain.doFilter(request, response);
    }
}

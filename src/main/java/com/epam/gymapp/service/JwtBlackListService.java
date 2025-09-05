package com.epam.gymapp.service;

import java.time.Instant;

public interface JwtBlackListService {
    void add(String token, Instant expiration);
    boolean isBlacklisted(String token);
}

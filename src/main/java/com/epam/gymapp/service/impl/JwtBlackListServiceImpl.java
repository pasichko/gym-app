package com.epam.gymapp.service.impl;

import com.epam.gymapp.service.JwtBlackListService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JwtBlackListServiceImpl implements JwtBlackListService {
    private final Map<String, Instant> blacklist = new ConcurrentHashMap<>();

    @Override
    public void add(String token, Instant expiration) {
        blacklist.put(token, expiration);
    }

    @Override
    public boolean isBlacklisted(String token) {
        Instant exp = blacklist.get(token);
        if (exp == null) return false;
        if (exp.isBefore(Instant.now())) {
            blacklist.remove(token);
            return false;
        }
        return true;
    }
}
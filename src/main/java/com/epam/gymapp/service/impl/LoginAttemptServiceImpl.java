package com.epam.gymapp.service.impl;

import com.epam.gymapp.service.LoginAttemptService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptServiceImpl implements LoginAttemptService {
    @Value("${max-attempts}")
    private int MAX_ATTEMPTS;
    @Value("${block-time}")
    private long BLOCK_TIME;
    private final Map<String, Integer> attempts = new ConcurrentHashMap<>();
    private final Map<String, Instant> blockedUsers = new ConcurrentHashMap<>();

    @Override
    public void loginSucceeded(String username) {
        attempts.remove(username);
        blockedUsers.remove(username);
    }

    @Override
    public void loginFailed(String username) {
        int current = attempts.getOrDefault(username, 0);
        current++;
        attempts.put(username, current);
        if (current >= MAX_ATTEMPTS) {
            blockedUsers.put(username, Instant.now().plusMillis(BLOCK_TIME));
        }
    }

    @Override
    public boolean isBlocked(String username) {
        Instant blockedUntil = blockedUsers.get(username);
        if (blockedUntil == null) return false;
        if (blockedUntil.isBefore(Instant.now())) {
            blockedUsers.remove(username);
            attempts.remove(username);
            return false;
        }
        return true;
    }
}

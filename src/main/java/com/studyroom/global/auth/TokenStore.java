package com.studyroom.global.auth;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {

    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    public String issue(Long memberId) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, memberId);
        return token;
    }

    public Optional<Long> find(String token) {
        return Optional.ofNullable(tokens.get(token));
    }
}

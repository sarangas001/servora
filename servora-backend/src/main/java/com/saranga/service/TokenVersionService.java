package com.saranga.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.saranga.repo.IUserRepo;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class TokenVersionService {

    private final IUserRepo repo;
    private final Cache<Integer, Integer> versions = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(1))
            .maximumSize(10_000)
            .build();

    public TokenVersionService(IUserRepo repo) {
        this.repo = repo;
    }

    public boolean isCurrent(Integer userId, int tokenVersion) {
        Integer current = versions.get(userId, id -> repo.findTokenVersion(id).orElse(null));
        return current != null && current == tokenVersion;
    }

    public void clear(Integer userId) {
        versions.invalidate(userId);
    }
}

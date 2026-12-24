package com.saranga.service;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import com.github.benmanes.caffeine.cache.Cache;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenDenylist
{
    private final Cache<String, Instant> revoked = Caffeine.newBuilder()
            .expireAfter(Expiry.creating((String id, Instant exp) ->
                    Duration.between(Instant.now(), exp)))
            .build();

    public void revoke(Claims claims)
    {
        if (claims.getId() == null || claims.getExpiration() == null) return;
        Instant exp = claims.getExpiration().toInstant();
        if (exp.isAfter(Instant.now()))
        {
            revoked.put(claims.getId(), exp);
        }
    }

    public boolean isRevoked(Claims claims)
    {
        return claims.getId() != null && revoked.getIfPresent(claims.getId()) != null;
    }
}

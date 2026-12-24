package com.saranga.service;

import com.saranga.enums.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class JWTService {
    public static final String CLAIM_USER_ID = "uid";
    public static final String CLAIM_ROLE = "role";
    public static final String CLAIMS_ATTRIBUTE = "jwtClaims";
    public static final String CLAIM_VERSION = "ver";

    private static final long VALIDITY_MS = 1000L * 60 * 30;

    private final SecretKey key;

    public JWTService(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    /**
     * The token carries the user's id and role, so requests can be authenticated
     * without a database lookup. Trade-off: a role change or deleted account takes
     * effect when the token expires (at most 30 minutes).
     */
    public String generateToken(Integer userId, String email, UserRole role,int tokenVersion) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(email)
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_ROLE, (role != null ? role : UserRole.CUSTOMER).name())
                .claim(CLAIM_VERSION, tokenVersion)
                .issuedAt(new Date(now))
                .expiration(new Date(now + VALIDITY_MS))
                .signWith(key)
                .compact();
    }

    /**
     * Verifies the signature and expiry and returns the claims, in one pass.
     * Throws JwtException (including ExpiredJwtException) when the token is invalid.
     */
    public Claims parse(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUserName(String token) {
        return parse(token).getSubject();
    }

}

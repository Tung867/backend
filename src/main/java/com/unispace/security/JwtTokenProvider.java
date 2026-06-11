package com.unispace.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/** JWT 발급/검증 (access + refresh). subject = email */
@Component
public class JwtTokenProvider {

    private final String secret;
    private final long validityMs;
    private final long refreshValidityMs;
    private SecretKey key;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.access-token-validity-ms}") long validityMs,
                            @Value("${jwt.refresh-token-validity-ms:604800000}") long refreshValidityMs) {
        this.secret = secret;
        this.validityMs = validityMs;
        this.refreshValidityMs = refreshValidityMs;
    }

    @PostConstruct
    void init() {
        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    public String createToken(String email, String role) {
        return build(email, role, validityMs);
    }

    public String createRefreshToken(String email) {
        return build(email, null, refreshValidityMs);
    }

    private String build(String subject, String role, long ttl) {
        Date now = new Date();
        JwtBuilder b = Jwts.builder().subject(subject).issuedAt(now)
                .expiration(new Date(now.getTime() + ttl)).signWith(key);
        if (role != null) b.claim("role", role);
        return b.compact();
    }

    public boolean validate(String token) {
        try { parse(token); return true; }
        catch (JwtException | IllegalArgumentException e) { return false; }
    }

    public String getUsername(String token) {
        return parse(token).getPayload().getSubject();
    }

    public String getRole(String token) {
        return parse(token).getPayload().get("role", String.class);
    }

    public long getValidityMs() {
        return validityMs;
    }

    private Jws<Claims> parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
    }
}

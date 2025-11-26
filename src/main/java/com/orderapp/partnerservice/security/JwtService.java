package com.orderapp.partnerservice.security;

import com.orderapp.partnerservice.entity.partnerdb.Partner;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtService {

    // Tạm thời hard-code secret, sau có thể đưa vào application.yml
    private static final String SECRET = "my-super-secret-key-for-partner-service-1234567890";
    private static final long EXPIRATION_MS = 24 * 60 * 60 * 1000L; // 1 ngày

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public String generateToken(Partner partner) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("phone", partner.getPhone());
        claims.put("type", partner.getType());
        claims.put("status", partner.getStatus());

        Instant now = Instant.now();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(partner.getId())         // subject = id partner
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusMillis(EXPIRATION_MS)))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractPartnerId(String token) {
        return getAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = getAllClaims(token);
            Date exp = claims.getExpiration();
            return exp == null || exp.after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private Claims getAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

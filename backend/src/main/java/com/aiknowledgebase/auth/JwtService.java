package com.aiknowledgebase.auth;

import com.aiknowledgebase.config.JwtProperties;
import com.aiknowledgebase.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtService {
  private final JwtProperties jwtProperties;
  private SecretKey signingKey;

  @PostConstruct
  public void init() {
    signingKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
  }

  public String generateToken(User user) {
    Instant now = Instant.now();
    Instant expiresAt = now.plus(jwtProperties.getExpiresMinutes(), ChronoUnit.MINUTES);
    return Jwts.builder()
        .subject(user.getUsername())
        .claim("dept", user.getDepartment().name())
        .issuedAt(Date.from(now))
        .expiration(Date.from(expiresAt))
        .signWith(signingKey)
        .compact();
  }

  public String extractUsername(String token) {
    return parseClaims(token).getSubject();
  }

  public boolean isTokenValid(String token, UserDetails userDetails) {
    String username = extractUsername(token);
    return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
  }

  public long getExpiresInSeconds() {
    return ChronoUnit.MINUTES.getDuration().getSeconds() * jwtProperties.getExpiresMinutes();
  }

  private boolean isTokenExpired(String token) {
    Date expiration = parseClaims(token).getExpiration();
    return expiration.before(new Date());
  }

  private Claims parseClaims(String token) {
    return Jwts.parser()
        .verifyWith(signingKey)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }
}

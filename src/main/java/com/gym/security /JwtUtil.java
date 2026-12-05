package com.gym.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

  @Value("${jwt.secret:gym-zanzibar-secret-key-2026-very-long-secret-key-change-this-1234567890}")
  private String secret;

  @Value("${jwt.expiration:86400000}")
  private long expiration;

  private SecretKey key() {
    return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  // Hii ndio AuthController inaita
  public String generate(String phone) {
    return Jwts.builder()
      .subject(phone)
      .issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis() + expiration))
      .signWith(key())
      .compact();
  }

  // Alias — kama sehemu nyingine inaita generateToken, pia itafanya kazi
  public String generateToken(String phone) {
    return generate(phone);
  }

  // Alias nyingine
  public String createToken(String phone) {
    return generate(phone);
  }

  public String extractPhone(String token) {
    return Jwts.parser()
      .verifyWith(key())
      .build()
      .parseSignedClaims(token)
      .getPayload()
      .getSubject();
  }

  // Alias — kama sehemu nyingine inaita getPhone / extractUsername
  public String getPhone(String token) {
    return extractPhone(token);
  }

  public String extractUsername(String token) {
    return extractPhone(token);
  }

  public boolean isValid(String token) {
    try {
      extractPhone(token);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  public boolean validateToken(String token) {
    return isValid(token);
  }
}

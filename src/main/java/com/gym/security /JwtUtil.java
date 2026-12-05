package com.gym.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

  @Value("${jwt.secret:gym-zanzibar-secret-key-2026-very-long-secret-key-change-this-1234567890}")
  private String secret;

  @Value("${jwt.expiration:86400000}")
  private long expiration;

  private SecretKey key() {
    return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  private Claims allClaims(String token) {
    return Jwts.parser()
      .verifyWith(key())
      .build()
      .parseSignedClaims(token)
      .getPayload();
  }

  public String generate(String phone) {
    return generate(phone, "", "");
  }

  public String generate(String phone, String groupName, String role) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("groupName", groupName == null ? "" : groupName);
    claims.put("role", role == null ? "" : role);
    return Jwts.builder()
      .claims(claims)
      .subject(phone)
      .issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis() + expiration))
      .signWith(key())
      .compact();
  }

  // MPYA: kwa ajili ya createdBy + fullName — haitavunja za zamani
  public String generate(String phone, String groupName, String role, Long userId, String fullName) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("groupName", groupName == null ? "" : groupName);
    claims.put("role", role == null ? "" : role);
    claims.put("userId", userId);
    claims.put("fullName", fullName == null ? "" : fullName);
    return Jwts.builder()
      .claims(claims)
      .subject(phone)
      .issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis() + expiration))
      .signWith(key())
      .compact();
  }

  public String generateToken(String phone) { return generate(phone); }
  public String generateToken(String phone, String groupName, String role) { return generate(phone, groupName, role); }
  public String createToken(String phone) { return generate(phone); }

  public String extractPhone(String token) {
    return allClaims(token).getSubject();
  }

  public String getPhone(String token) { return extractPhone(token); }
  public String extractUsername(String token) { return extractPhone(token); }

  public String getGroupName(String token) {
    try {
      Object v = allClaims(token).get("groupName");
      return v == null ? "" : v.toString();
    } catch (Exception e) { return ""; }
  }

  public String getRole(String token) {
    try {
      Object v = allClaims(token).get("role");
      return v == null ? "" : v.toString();
    } catch (Exception e) { return ""; }
  }

  public Long getUserId(String token) {
    try {
      Object v = allClaims(token).get("userId");
      return v == null ? null : Long.valueOf(v.toString());
    } catch (Exception e) { return null; }
  }

  public String getFullName(String token) {
    try {
      Object v = allClaims(token).get("fullName");
      return v == null ? "" : v.toString();
    } catch (Exception e) { return ""; }
  }

  public boolean isValid(String token) {
    try { allClaims(token); return true; } catch (Exception e) { return false; }
  }

  public boolean validate(String token) { return isValid(token); }
  public boolean validateToken(String token) { return isValid(token); }
}

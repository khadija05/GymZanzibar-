package com.gym.security;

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

  private final SecretKey key;
  private final long EXP = 1000L * 60 * 60 * 24 * 7; // siku 7

  public JwtUtil(@Value("${jwt.secret:GymZanzibarSuperSecretKey1234567890GymZanzibarSuperSecretKey}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String generateToken(String phone, String role, String group, Long userId) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("phone", phone);
    claims.put("role", role);
    claims.put("group", group);
    claims.put("userId", userId);
    return Jwts.builder()
      .subject(phone)
      .claims(claims)
      .issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis() + EXP))
      .signWith(key)
      .compact();
  }

  public boolean isValid(String token) {
    try {
      Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
      return true;
    } catch (Exception e) { return false; }
  }

  private Map<String, Object> claims(String token) {
    return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
  }

  public String extractPhone(String token) { return (String) claims(token).get("phone"); }
  public String getRole(String token) { return (String) claims(token).get("role"); }
  public String getGroupName(String token) { return (String) claims(token).get("group"); }
  public Long getUserId(String token) {
    Object v = claims(token).get("userId");
    if (v instanceof Number n) return n.longValue();
    return v == null ? null : Long.valueOf(v.toString());
  }
}

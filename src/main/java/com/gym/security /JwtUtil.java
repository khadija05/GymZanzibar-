package com.gym.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

  private final Key key;
  private final long EXP = 1000L * 60 * 60 * 24 * 7;

  public JwtUtil(@Value("${jwt.secret:GymZanzibarSuperSecretKey1234567890GymZanzibarSuperSecret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String generateToken(String phone, String role, String group, Long userId) {
    return Jwts.builder()
      .setSubject(phone)
      .claim("phone", phone)
      .claim("role", role)
      .claim("group", group)
      .claim("userId", userId)
      .setIssuedAt(new Date())
      .setExpiration(new Date(System.currentTimeMillis() + EXP))
      .signWith(key)
      .compact();
  }

  public boolean isValid(String token) {
    try { Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token); return true; }
    catch (Exception e) { return false; }
  }

  private Claims claims(String token) {
    return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
  }

  public String extractPhone(String token) { return claims(token).get("phone", String.class); }
  public String getRole(String token) { return claims(token).get("role", String.class); }
  public String getGroupName(String token) { return claims(token).get("group", String.class); }
  public Long getUserId(String token) { return claims(token).get("userId", Long.class); }
}

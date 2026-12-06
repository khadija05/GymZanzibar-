package com.gym.controller;

import com.gym.model.User;
import com.gym.repository.UserRepository;
import com.gym.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final UserRepository repo;
  private final PasswordEncoder enc;
  private final JwtUtil jwt;

  public AuthController(UserRepository repo, PasswordEncoder enc, JwtUtil jwt) {
    this.repo = repo; this.enc = enc; this.jwt = jwt;
  }

  @GetMapping("/ping")
  public Map<String, String> ping() { return Map.of("status", "OK"); }

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody User body) {
    if (body.getPhone() == null || body.getPhone().isBlank())
      return ResponseEntity.badRequest().body(Map.of("error", "Weka simu"));
    if (repo.findByPhone(body.getPhone()).isPresent())
      return ResponseEntity.badRequest().body(Map.of("error", "Simu hii tayari imesajiliwa"));
    if (body.getRole() == null || body.getRole().isBlank()) body.setRole("MWANACHAMA");
    body.setPassword(enc.encode(body.getPassword()));
    if ("ADMIN".equals(body.getRole())) body.setActive(true);
    else body.setActive(false);
    User saved = repo.save(body);
    return ResponseEntity.ok(Map.of("message", "Umejisajili! Subiri Admin / Katibu akuweke ACTIVE ndio uingie.", "id", saved.getId()));
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody Map<String, String> b) {
    User u = repo.findByPhone(b.get("phone")).orElse(null);
    if (u == null) return ResponseEntity.badRequest().body(Map.of("error", "Simu haipo. Jisajili kwanza."));
    if (!u.isActive()) return ResponseEntity.status(403).body(Map.of("error", "Akaunti yako bado haija-thibitishwa. Msubiri Admin / Katibu akuweke ACTIVE."));
    if (!enc.matches(b.get("password"), u.getPassword()))
      return ResponseEntity.badRequest().body(Map.of("error", "Password si sahihi"));
    String token = jwt.generate(u.getPhone(), u.getGroupName(), u.getRole(), u.getId(), u.getFullName());
    Map<String, Object> user = Map.of("id", u.getId(), "fullName", u.getFullName(), "phone", u.getPhone(), "groupName", u.getGroupName(), "role", u.getRole(), "active", u.isActive());
    return ResponseEntity.ok(Map.of("token", token, "user", user));
  }
}

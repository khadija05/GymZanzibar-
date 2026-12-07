package com.gym.controller;

import com.gym.model.User;
import com.gym.repository.UserRepository;
import com.gym.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

  private final UserRepository repo;
  private final PasswordEncoder enc;
  private final JwtUtil jwt;

  public AuthController(UserRepository repo, PasswordEncoder enc, JwtUtil jwt) {
    this.repo = repo; this.enc = enc; this.jwt = jwt;
  }

  @GetMapping("/ping")
  public Map<String, String> ping() {
    return Map.of("status", "OK");
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody User body) {
    try {
      if (body.getPhone() == null || body.getPhone().isBlank())
        return ResponseEntity.badRequest().body(Map.of("error", "Weka simu"));

      if (repo.findByPhone(body.getPhone()).isPresent())
        return ResponseEntity.badRequest().body(Map.of("error", "Simu hii tayari imesajiliwa"));

      if (body.getRole() == null || body.getRole().isBlank())
        body.setRole("MWANACHAMA");

      if (body.getGroupName() == null) body.setGroupName("");
      if (body.getFullName() == null) body.setFullName("");

      // === NYONGEZA 1: Field za Mwanachama - zisipotumwa ziwe tupu ili isivunjike ===
      if (body.getAddress() == null) body.setAddress("");
      if (body.getReason() == null) body.setReason("");
      if (body.getPhoto() == null) body.setPhoto("");
      // dob inaweza kuwa null - hakuna shida

      if (body.getPassword() == null || body.getPassword().isBlank())
        return ResponseEntity.badRequest().body(Map.of("error", "Weka password"));

      body.setPassword(enc.encode(body.getPassword()));

      // === NYONGEZA 2: LOGIC YA ACTIVE - HAPA NDIPO KULIKUWA NA SHIDA ===
      // 1. Katibu kamu-add (katibu.html inatuma active:true) -> ACTIVE mara moja
      // 2. ADMIN anajiwasha mwenyewe -> ACTIVE
      // 3. Mwanachama / Katibu / Muhasibu akijisajili mwenyewe -> FALSE, anasubiri ku-active
      if (Boolean.TRUE.equals(body.getActive())) {
        body.setActive(Boolean.TRUE);
      } else if ("ADMIN".equals(body.getRole())) {
        body.setActive(Boolean.TRUE);
      } else {
        body.setActive(Boolean.FALSE);
      }

      User saved = repo.save(body);
      return ResponseEntity.ok(Map.of("message", "Umejisajili! Subiri Admin / Katibu akuweke ACTIVE ndio uingie.", "id", saved.getId()));
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.status(500).body(Map.of("error", "Register error: " + e.getMessage()));
    }
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody Map<String, String> b) {
    try {
      String phone = b.get("phone");
      String pass = b.get("password");

      if (phone == null || phone.isBlank() || pass == null || pass.isBlank())
        return ResponseEntity.badRequest().body(Map.of("error", "Weka simu na password"));

      User u = repo.findByPhone(phone).orElse(null);
      if (u == null)
        return ResponseEntity.badRequest().body(Map.of("error", "Simu haipo. Jisajili kwanza."));

      if (!u.isActive())
        return ResponseEntity.status(403).body(Map.of("error", "Akaunti yako bado haija-thibitishwa. Msubiri Admin / Katibu akuweke ACTIVE."));

      if (u.getPassword() == null || !enc.matches(pass, u.getPassword()))
        return ResponseEntity.badRequest().body(Map.of("error", "Password si sahihi"));

      String group = u.getGroupName() == null ? "" : u.getGroupName();
      String name = u.getFullName() == null ? "" : u.getFullName();
      String role = u.getRole() == null ? "" : u.getRole();
      // === NYONGEZA 3: Rudisha picha pia kwenye login ===
      String photo = u.getPhoto() == null ? "" : u.getPhoto();

      String token = jwt.generate(u.getPhone(), group, role, u.getId(), name);

      // Tum

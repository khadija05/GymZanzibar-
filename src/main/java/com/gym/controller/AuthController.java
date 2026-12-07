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
    this.repo = repo;
    this.enc = enc;
    this.jwt = jwt;
  }

  // ✅ KINGA: Kama photo inashida, rudi "" tu, usiharibu login
  private String safePhoto(User u) {
    try {
      String p = u.getPhoto();
      return p == null ? "" : p;
    } catch (Exception e) {
      return "";
    }
  }

  @GetMapping("/ping")
  public Map<String, String> ping() {
    return Map.of("status", "OK");
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody User body) {
    try {
      if (body.getPhone() == null || body.getPhone().isBlank()) {
        return ResponseEntity.badRequest().body(Map.of("error", "Weka simu"));
      }
      if (repo.findByPhone(body.getPhone()).isPresent()) {
        return ResponseEntity.badRequest().body(Map.of("error", "Simu hii tayari imesajiliwa"));
      }
      if (body.getRole() == null || body.getRole().isBlank()) {
        body.setRole("MWANACHAMA");
      }
      if (body.getGroupName() == null) body.setGroupName("");
      if (body.getFullName() == null) body.setFullName("");
      if (body.getAddress() == null) body.setAddress("");
      if (body.getReason() == null) body.setReason("");
      if (body.getPhoto() == null) body.setPhoto("");

      if (body.getPassword() == null || body.getPassword().isBlank()) {
        return ResponseEntity.badRequest().body(Map.of("error", "Weka password"));
      }

      body.setPassword(enc.encode(body.getPassword()));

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

      if (phone == null || phone.isBlank() || pass == null || pass.isBlank()) {
        return ResponseEntity.badRequest().body(Map.of("error", "Weka simu na password"));
      }

      User u = repo.findByPhone(phone).orElse(null);
      if (u == null) {
        return ResponseEntity.badRequest().body(Map.of("error", "Simu haipo. Jisajili kwanza."));
      }

      if (!u.isActive()) {
        return ResponseEntity.status(403).body(Map.of("error", "Akaunti yako bado haija-thibitishwa. Msubiri Admin / Katibu akuweke ACTIVE."));
      }

      if (u.getPassword() == null || !enc.matches(pass, u.getPassword())) {
        return ResponseEntity.badRequest().body(Map.of("error", "Password si sahihi"));
      }

      String group = u.getGroupName() == null ? "" : u.getGroupName();
      String name = u.getFullName() == null ? "" : u.getFullName();
      String role = u.getRole() == null ? "" : u.getRole();
      // ✅ IMEFIXIWA: usisome photo moja kwa moja
      String photo = safePhoto(u);

      String token = jwt.generateToken(u.getPhone(), role, group, u.getId());

      Map<String, Object> user = new HashMap<>();
      user.put("id", u.getId());
      user.put("fullName", name);
      user.put("phone", u.getPhone());
      user.put("groupName", group);
      user.put("role", role);
      user.put("active", u.isActive());
      user.put("photo", photo);
      user.put("dob", u.getDob() == null ? "" : u.getDob().toString());
      user.put("address", u.getAddress() == null ? "" : u.getAddress());
      user.put("reason", u.getReason() == null ? "" : u.getReason());

      return ResponseEntity.ok(Map.of("token", token, "user", user));
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.status(500).body(Map.of("error", "Login error: " + e.getMessage()));
    }
  }

  @PutMapping("/activate/{id}")
  public ResponseEntity<?> activate(@PathVariable Long id) {
    User u = repo.findById(id).orElse(null);
    if (u == null) {
      return ResponseEntity.badRequest().body(Map.of("error", "Hayupo"));
    }
    u.setActive(true);
    repo.save(u);
    return ResponseEntity.ok(Map.of("message", "Ame-active"));
  }

  @GetMapping("/members/{groupName}")
  public List<Map<String, Object>> members(@PathVariable String groupName) {
    List<Map<String, Object>> out = new ArrayList<>();
    for (User u : repo.findAll()) {
      if (!"MWANACHAMA".equals(u.getRole())) {
        continue;
      }
      if (!groupName.equals(u.getGroupName())) {
        continue;
      }
      Map<String, Object> m = new HashMap<>();
      m.put("id", u.getId());
      m.put("fullName", u.getFullName() == null ? "" : u.getFullName());
      m.put("phone", u.getPhone() == null ? "" : u.getPhone());
      m.put("groupName", u.getGroupName() == null ? "" : u.getGroupName());
      m.put("active", u.isActive());
      m.put("dob", u.getDob() == null ? "" : u.getDob().toString());
      m.put("address", u.getAddress() == null ? "" : u.getAddress());
      m.put("reason", u.getReason() == null ? "" : u.getReason());
      // ✅ IMEFIXIWA hapa pia
      m.put("photo", safePhoto(u));
      out.add(m);
    }
    return out;
  }
}

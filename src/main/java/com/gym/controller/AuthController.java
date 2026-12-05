package com.gym.controller;

import com.gym.security.JwtUtil;
import com.gym.model.User;
import com.gym.repository.UserRepository;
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

  public AuthController(UserRepository r, PasswordEncoder e, JwtUtil j) {
    repo = r;
    enc = e;
    jwt = j;
  }

  @GetMapping("/ping")
  public Map<String, String> ping() {
    return Map.of("status", "OK");
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody Map<String, String> b) {
    try {
      String phone = b.get("phone") == null ? "" : b.get("phone").trim();
      String name = b.get("fullName") == null ? "" : b.get("fullName").trim();
      String group = b.get("groupName") == null ? "" : b.get("groupName").trim();
      String pass = b.get("password") == null ? "" : b.get("password");
      String role = b.get("role") == null ? "KATIBU" : b.get("role").trim().toUpperCase();
      if (phone.isEmpty() || name.isEmpty() || group.isEmpty() || pass.isEmpty()) {
        return ResponseEntity.badRequest().body(Map.of("error", "Jaza sehemu zote"));
      }
      if (repo.findByPhone(phone).isPresent()) {
        return ResponseEntity.badRequest().body(Map.of("error", "Namba hii imeshasajiliwa. Ingia badala yake."));
      }
      User u = new User();
      u.setFullName(name);
      u.setPhone(phone);
      u.setGroupName(group);
      u.setRole(role);
      u.setPassword(enc.encode(pass));
      repo.save(u);
      return ResponseEntity.ok(Map.of("message", "Umejisajili!"));
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.status(500).body(Map.of("error", "Server error: " + e.getMessage()));
    }
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody Map<String, String> b) {
    try {
      String phone = b.get("phone") == null ? "" : b.get("phone").trim();
      String pass = b.get("password") == null ? "" : b.get("password");
      Optional<User> opt = repo.findByPhone(phone);
      if (opt.isEmpty()) {
        return ResponseEntity.status(401).body(Map.of("error", "Namba haijapatikana. Jisajili kwanza."));
      }
      User u = opt.get();
      if (!enc.matches(pass, u.getPassword())) {
        return ResponseEntity.status(401).body(Map.of("error", "Password si sahihi"));
      }
      // MUHIMU: Tunatuma group + role ndani ya token, ndio Member/Contribution wajue group
      String token = jwt.generate(u.getPhone(), u.getGroupName(), u.getRole());
      Map<String, Object> userMap = new HashMap<>();
      userMap.put("id", u.getId());
      userMap.put("fullName", u.getFullName());
      userMap.put("phone", u.getPhone());
      userMap.put("groupName", u.getGroupName());
      userMap.put("role", u.getRole());
      return ResponseEntity.ok(Map.of("token", token, "user", userMap));
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.status(500).body(Map.of("error", "Server error: " + e.getMessage()));
    }
  }
}

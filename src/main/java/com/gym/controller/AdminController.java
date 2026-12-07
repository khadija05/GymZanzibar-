package com.gym.controller;

import com.gym.model.User;
import com.gym.repository.UserRepository;
import com.gym.repository.ContributionRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

  private final UserRepository repo;
  private final ContributionRepository contributionRepo;

  public AdminController(UserRepository r, ContributionRepository c) {
    this.repo = r;
    this.contributionRepo = c;
  }

  // === Angalia role kutoka JwtFilter — sio kutoka Spring Security ===
  private boolean isAdmin(HttpServletRequest req) {
    Object role = req.getAttribute("role");
    if (role != null) return "ADMIN".equalsIgnoreCase(role.toString());
    // Fallback: kama Filter haikuweka attribute, angalia Authentication
    var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
    if (auth == null) return false;
    return auth.getAuthorities().stream().anyMatch(a ->
      a.getAuthority().equalsIgnoreCase("ADMIN") ||
      a.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
  }
@GetMapping("/debug")
public ResponseEntity<?> debug(HttpServletRequest req) {
  var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
  return ResponseEntity.ok(Map.of(
    "phone_attr", String.valueOf(req.getAttribute("phone")),
    "role_attr", String.valueOf(req.getAttribute("role")),
    "auth_name", auth == null ? "null" : String.valueOf(auth.getName()),
    "authorities", auth == null ? "null" : auth.getAuthorities().toString(),
    "authenticated", auth == null ? false : auth.isAuthenticated()
  ));
}
  @GetMapping("/users")
  public ResponseEntity<?> users(HttpServletRequest req) {
    if (!isAdmin(req)) return ResponseEntity.status(403).body(Map.of("error", "Si Admin - role: " + req.getAttribute("role")));
    return ResponseEntity.ok(repo.findAll());
  }

  @PutMapping("/users/{id}/active")
  public ResponseEntity<?> active(@PathVariable Long id, @RequestBody Map<String, Boolean> b, HttpServletRequest req) {
    if (!isAdmin(req)) return ResponseEntity.status(403).body(Map.of("error", "Si Admin"));
    User u = repo.findById(id).orElse(null);
    if (u == null) return ResponseEntity.notFound().build();
    u.setActive(Boolean.TRUE.equals(b.get("active")));
    repo.save(u);
    return ResponseEntity.ok(Map.of("active", u.isActive()));
  }

  @DeleteMapping("/users/{id}")
  public ResponseEntity<?> deleteUser(@PathVariable Long id, HttpServletRequest req) {
    if (!isAdmin(req)) return ResponseEntity.status(403).body(Map.of("error", "Si Admin"));
    User u = repo.findById(id).orElse(null);
    if (u == null) return ResponseEntity.notFound().build();
    try { contributionRepo.deleteByUserId(id); } catch (Exception e1) {
      try { contributionRepo.deleteByMemberId(id); } catch (Exception e2) {}
    }
    repo.delete(u);
    return ResponseEntity.ok(Map.of("message", "Account imefutwa"));
  }
}

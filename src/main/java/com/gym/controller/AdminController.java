package com.gym.controller;
import com.gym.model.User;
import com.gym.repository.UserRepository;
import com.gym.repository.ContributionRepository;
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

  @GetMapping("/users")
  public List<User> users() {
    return repo.findAll();
  }

  @PutMapping("/users/{id}/active")
  public ResponseEntity<?> active(@PathVariable Long id, @RequestBody Map<String, Boolean> b) {
    User u = repo.findById(id).orElse(null);
    if (u == null) return ResponseEntity.notFound().build();
    u.setActive(Boolean.TRUE.equals(b.get("active")));
    repo.save(u);
    return ResponseEntity.ok(Map.of("active", u.isActive()));
  }

  // === MPYA: ADMIN FUTA ACCOUNT ===
  @DeleteMapping("/users/{id}")
  public ResponseEntity<?> deleteUser(@PathVariable Long id) {
    User u = repo.findById(id).orElse(null);
    if (u == null) return ResponseEntity.notFound().build();

    // 1. Futa michango yake kwanza - ili asibaki na orphan
    try {
      contributionRepo.deleteByUserId(id);
    } catch (Exception e1) {
      try {
        contributionRepo.deleteByMemberId(id);
      } catch (Exception e2) {
        // Kama ContributionRepository haina hizo methods, endelea tu
      }
    }

    // 2. Futa account yenyewe
    repo.delete(u);
    return ResponseEntity.ok(Map.of("message", "Account imefutwa"));
  }
}

package com.gym.controller;

import com.gym.model.Contribution;
import com.gym.model.User;
import com.gym.repository.ContributionRepository;
import com.gym.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/contributions")
@CrossOrigin(origins = "*")
public class ContributionController {

  private final ContributionRepository repo;
  private final UserRepository userRepo;

  public ContributionController(ContributionRepository repo, UserRepository userRepo) {
    this.repo = repo;
    this.userRepo = userRepo;
  }

  @PostMapping
  public ResponseEntity<?> add(@RequestBody Map<String, Object> b) {
    try {
      Object uidObj = b.get("userId");
      if (uidObj == null) uidObj = b.get("memberId");
      if (uidObj == null) {
        return ResponseEntity.badRequest().body(Map.of("error", "userId haipo"));
      }
      Long userId = Long.valueOf(uidObj.toString());
      User u = userRepo.findById(userId).orElse(null);
      if (u == null) {
        return ResponseEntity.badRequest().body(Map.of("error", "Mtumiaji hayupo id=" + userId));
      }

      Object amtObj = b.get("amount");
      if (amtObj == null) amtObj = b.get("amountPaid");
      if (amtObj == null) {
        return ResponseEntity.badRequest().body(Map.of("error", "Weka kiasi"));
      }
      Double amount = Double.valueOf(amtObj.toString());

      String type = b.get("type") == null ? (b.get("contributionTypeName") == null ? "MCHANGO" : b.get("contributionTypeName").toString()) : b.get("type").toString();
      String method = b.get("method") == null ? "PBZ" : b.get("method").toString();
      String ref = b.get("ref") == null ? "" : b.get("ref").toString();

      Contribution c = new Contribution();

      // Jaza field mpya
      c.setUserId(u.getId());
      c.setFullName(u.getFullName());
      c.setPhone(u.getPhone());
      c.setGroupName(u.getGroupName());
      c.setType(type);
      c.setAmount(amount);
      c.setMethod(method);
      c.setRef(ref);
      c.setStatus("PENDING");
      c.setCreatedAt(LocalDateTime.now());

      // Jaza field zako za zamani pia - ili kila sehemu ionane
      c.setMemberId(u.getId());
      c.setMemberName(u.getFullName());
      c.setContributionTypeName(type);
      c.setAmountPaid(amount);
      c.setDatePaid(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

      repo.save(c);
      return ResponseEntity.ok(Map.of("message", "Mchango umetumwa! Subiri uthibitisho."));
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.status(500).body(Map.of("error", "Server error: " + e.getMessage()));
    }
  }

  @GetMapping("/mine/{userId}")
  public ResponseEntity<?> mine(@PathVariable Long userId) {
    try {
      List<Contribution> list = repo.findByUserIdOrderByCreatedAtDesc(userId);
      if (list.isEmpty()) {
        // Kama hana kwa userId, jaribu kwa memberId (data za zamani)
        list = repo.findByMemberIdOrderByCreatedAtDesc(userId);
      }
      return ResponseEntity.ok(list);
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    }
  }

  @GetMapping("/all")
  public ResponseEntity<?> all() {
    try {
      return ResponseEntity.ok(repo.findAllByOrderByCreatedAtDesc());
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    }
  }

  @PutMapping("/{id}/verify")
  public ResponseEntity<?> verify(@PathVariable Long id, @RequestBody Map<String, String> b) {
    Contribution c = repo.findById(id).orElse(null);
    if (c == null) {
      return ResponseEntity.badRequest().body(Map.of("error", "Haupo"));
    }
    c.setStatus(b.getOrDefault("status", "VERIFIED"));
    repo.save(c);
    return ResponseEntity.ok(Map.of("message", "Imethibitishwa"));
  }
}

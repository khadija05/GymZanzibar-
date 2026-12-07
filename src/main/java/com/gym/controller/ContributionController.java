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
      // === IMEBADILISHWA: Heshimu status kutoka frontend ===
      // Mwanachama -> PENDING, Mhasibu -> VERIFIED
      c.setStatus(b.get("status") == null ? "PENDING" : b.get("status").toString());
      c.setCreatedAt(LocalDateTime.now());

      // Jaza field zako za zamani pia
      c.setMemberId(u.getId());
      c.setMemberName(u.getFullName());
      c.setContributionTypeName(type);
      if (b.get("contributionTypeId") != null) {
        try { c.setContributionTypeId(Long.valueOf(b.get("contributionTypeId").toString())); } catch (Exception ignored) {}
      }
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

  // === NYONGEZA: Hariri Mchango - inaitwa na muhasibu.html ===
  @PutMapping("/{id}")
  public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> b) {
    try {
      Contribution c = repo.findById(id).orElse(null);
      if (c == null) return ResponseEntity.badRequest().body(Map.of("error", "Haupo"));
      if (b.get("amount") != null) {
        Double a = Double.valueOf(b.get("amount").toString());
        c.setAmount(a); c.setAmountPaid(a);
      }
      if (b.get("amountPaid") != null) {
        Double a = Double.valueOf(b.get("amountPaid").toString());
        c.setAmountPaid(a); c.setAmount(a);
      }
      if (b.get("type") != null) { c.setType(b.get("type").toString()); c.setContributionTypeName(b.get("type").toString()); }
      if (b.get("contributionTypeName") != null) { c.setContributionTypeName(b.get("contributionTypeName").toString()); c.setType(b.get("contributionTypeName").toString()); }
      if (b.get("status") != null) c.setStatus(b.get("status").toString());
      repo.save(c);
      return ResponseEntity.ok(Map.of("message", "Imerekebishwa"));
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    }
  }

  // === NYONGEZA: Futa Mchango - inaitwa na muhasibu.html ===
  @DeleteMapping("/{id}")
  public ResponseEntity<?> delete(@PathVariable Long id) {
    try {
      repo.deleteById(id);
      return ResponseEntity.ok(Map.of("message", "Imefutwa"));
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    }
  }
}

package com.gym.controller;
import com.gym.model.ContributionType;
import com.gym.repository.ContributionTypeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/contribution-types")
@CrossOrigin(origins = "*")
public class ContributionTypeController {
  private final ContributionTypeRepository repo;
  public ContributionTypeController(ContributionTypeRepository repo){ this.repo = repo; }

  @GetMapping
  public ResponseEntity<?> all(@RequestParam(required = false) String group) {
    try {
      if (group != null && !group.isBlank()) {
        List<ContributionType> list = repo.findByGroupName(group);
        if (list.isEmpty()) return ResponseEntity.ok(repo.findAllByOrderByIdDesc());
        return ResponseEntity.ok(list);
      }
      return ResponseEntity.ok(repo.findAllByOrderByIdDesc());
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    }
  }

  @GetMapping("/group/{groupName}")
  public ResponseEntity<?> byGroup(@PathVariable String groupName) {
    List<ContributionType> list = repo.findByGroupName(groupName);
    if (list.isEmpty()) return ResponseEntity.ok(repo.findAllByOrderByIdDesc());
    return ResponseEntity.ok(list);
  }

  @PostMapping
  public ResponseEntity<?> add(@RequestBody Map<String, Object> b) {
    try {
      ContributionType t = new ContributionType();
      t.setName(b.get("name") == null ? "" : b.get("name").toString());
      t.setAmount(b.get("amount") == null ? 0.0 : Double.valueOf(b.get("amount").toString()));
      Object times = b.get("timesPerYear");
      if (times == null) times = b.get("times");
      t.setTimesPerYear(times == null ? 52 : Integer.valueOf(times.toString()));
      t.setGroupName(b.get("groupName") == null ? "" : b.get("groupName").toString());
      repo.save(t);
      return ResponseEntity.ok(Map.of("message", "Aina imesajiliwa"));
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    }
  }

  // === NYONGEZA: Hariri Aina - inaitwa na muhasibu.html ===
  @PutMapping("/{id}")
  public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> b) {
    try {
      ContributionType t = repo.findById(id).orElse(null);
      if (t == null) return ResponseEntity.badRequest().body(Map.of("error", "Haipo"));
      if (b.get("name") != null) t.setName(b.get("name").toString());
      if (b.get("amount") != null) t.setAmount(Double.valueOf(b.get("amount").toString()));
      if (b.get("timesPerYear") != null) t.setTimesPerYear(Integer.valueOf(b.get("timesPerYear").toString()));
      if (b.get("groupName") != null) t.setGroupName(b.get("groupName").toString());
      repo.save(t);
      return ResponseEntity.ok(Map.of("message", "Imerekebishwa"));
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    }
  }

  // === NYONGEZA: Futa Aina - inaitwa na muhasibu.html ===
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

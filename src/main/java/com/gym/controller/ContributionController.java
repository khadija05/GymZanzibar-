package com.gym.controller;

import com.gym.model.Contribution;
import com.gym.model.ContributionType;
import com.gym.model.Member;
import com.gym.repository.ContributionRepository;
import com.gym.repository.ContributionTypeRepository;
import com.gym.repository.MemberRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/contributions")
public class ContributionController {

  private final ContributionRepository cRepo;
  private final ContributionTypeRepository tRepo;
  private final MemberRepository mRepo;

  public ContributionController(ContributionRepository c, ContributionTypeRepository t, MemberRepository m) {
    this.cRepo = c; this.tRepo = t; this.mRepo = m;
  }

  private String group(HttpServletRequest req) {
    Object v = req.getAttribute("groupName");
    return v == null ? "" : v.toString();
  }

  @GetMapping("/types")
  public List<ContributionType> types(HttpServletRequest req) { return tRepo.findByGroupName(group(req)); }

  @PostMapping("/types")
  public ContributionType createType(@RequestBody ContributionType t, HttpServletRequest req) {
    t.setGroupName(group(req));
    return tRepo.save(t);
  }

  @PutMapping("/types/{id}")
  public ResponseEntity<?> updateType(@PathVariable Long id, @RequestBody ContributionType b) {
    ContributionType t = tRepo.findById(id).orElse(null);
    if (t == null) return ResponseEntity.notFound().build();
    t.setName(b.getName()); t.setAmount(b.getAmount()); t.setTimesPerYear(b.getTimesPerYear());
    return ResponseEntity.ok(tRepo.save(t));
  }

  @DeleteMapping("/types/{id}")
  public ResponseEntity<?> delType(@PathVariable Long id) {
    tRepo.deleteById(id);
    return ResponseEntity.ok(Map.of("ok", true));
  }

  @GetMapping
  public List<Contribution> list(HttpServletRequest req) { return cRepo.findByGroupName(group(req)); }

  @GetMapping("/total")
  public Map<String, Double> total(HttpServletRequest req) {
    double sum = cRepo.findByGroupName(group(req)).stream()
      .mapToDouble(c -> c.getAmountPaid() == null ? 0 : c.getAmountPaid()).sum();
    return Map.of("total", sum);
  }

  @PostMapping
  public ResponseEntity<?> create(@RequestBody Contribution c, HttpServletRequest req) {
    Member m = mRepo.findById(c.getMemberId()).orElse(null);
    if (m == null) return ResponseEntity.badRequest().body(Map.of("error", "Mwanachama hapatikani"));
    ContributionType t = tRepo.findById(c.getContributionTypeId()).orElse(null);
    if (t == null) return ResponseEntity.badRequest().body(Map.of("error", "Aina hapatikani"));
    c.setMemberName(m.getFullName());
    c.setContributionTypeName(t.getName());
    c.setGroupName(group(req));
    c.setDatePaid(LocalDate.now().toString());
    return ResponseEntity.ok(cRepo.save(c));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Contribution b) {
    Contribution c = cRepo.findById(id).orElse(null);
    if (c == null) return ResponseEntity.notFound().build();
    Member m = mRepo.findById(b.getMemberId()).orElse(null);
    ContributionType t = tRepo.findById(b.getContributionTypeId()).orElse(null);
    if (m != null) { c.setMemberId(m.getId()); c.setMemberName(m.getFullName()); }
    if (t != null) { c.setContributionTypeId(t.getId()); c.setContributionTypeName(t.getName()); }
    c.setAmountPaid(b.getAmountPaid());
    return ResponseEntity.ok(cRepo.save(c));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> del(@PathVariable Long id) {
    cRepo.deleteById(id);
    return ResponseEntity.ok(Map.of("ok", true));
  }
}

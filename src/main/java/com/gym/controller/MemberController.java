package com.gym.controller;

import com.gym.model.Member;
import com.gym.model.User;
import com.gym.repository.MemberRepository;
import com.gym.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {

  private final MemberRepository mRepo;
  private final UserRepository uRepo;
  private final PasswordEncoder enc;

  public MemberController(MemberRepository m, UserRepository u, PasswordEncoder e) {
    this.mRepo = m; this.uRepo = u; this.enc = e;
  }

  private String group(HttpServletRequest req) {
    Object v = req.getAttribute("groupName");
    return v == null ? "" : v.toString();
  }

  private Long userId(HttpServletRequest req) {
    Object v = req.getAttribute("userId");
    return v == null ? null : Long.valueOf(v.toString());
  }

  @GetMapping
  public List<Member> list(HttpServletRequest req) {
    return mRepo.findByGroupName(group(req));
  }

  @PostMapping
  public ResponseEntity<?> create(@RequestBody Member m, HttpServletRequest req) {
    if (m.getFullName() == null || m.getFullName().isBlank())
      return ResponseEntity.badRequest().body(Map.of("error", "Jaza jina"));
    if (m.getPhone() == null || m.getPhone().isBlank())
      return ResponseEntity.badRequest().body(Map.of("error", "Jaza simu"));
    if (m.getReason() == null || m.getReason().isBlank())
      return ResponseEntity.badRequest().body(Map.of("error", "Chagua sababu ya mazoezi"));
    m.setGroupName(group(req));
    m.setCreatedBy(userId(req));
    if (m.getRole() == null) m.setRole("MWANACHAMA");
    m.setActive(false);
    String rawPass = (m.getPassword() != null && !m.getPassword().isBlank()) ? m.getPassword() : "123456";
    m.setPassword(enc.encode(rawPass));
    Member saved = mRepo.save(m);
    if (uRepo.findByPhone(m.getPhone()).isEmpty()) {
      User u = new User();
      u.setFullName(m.getFullName());
      u.setPhone(m.getPhone());
      u.setPassword(m.getPassword());
      u.setGroupName(m.getGroupName());
      u.setRole("MWANACHAMA");
      u.setActive(false);
      uRepo.save(u);
    }
    return ResponseEntity.ok(saved);
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Member b, HttpServletRequest req) {
    Member m = mRepo.findById(id).orElse(null);
    if (m == null) return ResponseEntity.notFound().build();
    if (!Objects.equals(m.getGroupName(), group(req)))
      return ResponseEntity.status(403).body(Map.of("error", "Si wa kikundi chako"));
    m.setFullName(b.getFullName());
    m.setPhone(b.getPhone());
    m.setDob(b.getDob());
    m.setAddress(b.getAddress());
    m.setReason(b.getReason());
    if (b.getImage() != null && !b.getImage().isBlank()) m.setImage(b.getImage());
    if (b.getPassword() != null && !b.getPassword().isBlank()) m.setPassword(enc.encode(b.getPassword()));
    return ResponseEntity.ok(mRepo.save(m));
  }

  @PutMapping("/{id}/active")
  public ResponseEntity<?> active(@PathVariable Long id, @RequestBody Map<String, Boolean> b) {
    Member m = mRepo.findById(id).orElse(null);
    if (m == null) return ResponseEntity.notFound().build();
    m.setActive(Boolean.TRUE.equals(b.get("active")));
    mRepo.save(m);
    uRepo.findByPhone(m.getPhone()).ifPresent(u -> { u.setActive(m.isActive()); uRepo.save(u); });
    return ResponseEntity.ok(Map.of("active", m.isActive()));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> del(@PathVariable Long id) {
    mRepo.deleteById(id);
    return ResponseEntity.ok(Map.of("ok", true));
  }
}

package com.gym.controller;
import com.gym.model.Member;
import com.gym.repository.MemberRepository;
import com.gym.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/members")
public class MemberController {
  @Autowired private MemberRepository repo;
  @Autowired private JwtUtil jwt;
  private String group(HttpServletRequest req){
    return jwt.getGroupName(req.getHeader("Authorization").substring(7));
  }
  private String phone(HttpServletRequest req){
    return jwt.getPhone(req.getHeader("Authorization").substring(7));
  }
  @PostMapping
  public ResponseEntity<?> add(@RequestBody Map<String,String> b, HttpServletRequest req){
    Member m = new Member();
    m.setFullName(b.get("fullName"));
    m.setDob(LocalDate.parse(b.get("dob")));
    m.setAddress(b.get("address"));
    m.setImage(b.get("image"));
    m.setReason(b.get("reason"));
    m.setGroupName(group(req));
    m.setKatibuPhone(phone(req));
    repo.save(m);
    return ResponseEntity.ok(Map.of("message","Mwanachama amesajiliwa"));
  }
  @GetMapping
  public List<Member> list(HttpServletRequest req){
    return repo.findByGroupName(group(req));
  }
  @GetMapping("/{id}")
  public Member one(@PathVariable Long id){
    return repo.findById(id).orElseThrow();
  }
  @DeleteMapping("/{id}")
  public Map<String,String> delete(@PathVariable Long id){
    repo.deleteById(id);
    return Map.of("message","Amefutwa");
  }
}

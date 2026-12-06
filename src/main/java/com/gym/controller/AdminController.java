
package com.gym.controller;
import com.gym.model.User; import com.gym.repository.UserRepository;
import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/admin")
public class AdminController {
  private final UserRepository repo; public AdminController(UserRepository r){repo=r;}
  @GetMapping("/users") public List<User> users(){ return repo.findAll(); }
  @PutMapping("/users/{id}/active") public ResponseEntity<?> active(@PathVariable Long id, @RequestBody Map<String,Boolean> b){
    User u=repo.findById(id).orElse(null); if(u==null) return ResponseEntity.notFound().build();
    u.setActive(Boolean.TRUE.equals(b.get("active"))); repo.save(u);
    return ResponseEntity.ok(Map.of("active",u.isActive()));
  }
}


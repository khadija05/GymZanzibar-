package com.gym.controller;
import com.gym.model.User;
import com.gym.repository.UserRepository;
import com.gym.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
  @Autowired private UserRepository users; @Autowired private PasswordEncoder encoder; @Autowired private JwtUtil jwt;
  @GetMapping("/ping") public Map<String,String> ping(){ return Map.of("status","OK"); }
  @PostMapping("/register") public ResponseEntity<?> register(@RequestBody Map<String,String> b){
    if(users.findByPhone(b.get("phone")).isPresent()) return ResponseEntity.badRequest().body(Map.of("error","Namba hii tayari imesajiliwa"));
    User u=new User(); u.setFullName(b.get("fullName")); u.setPhone(b.get("phone")); u.setPassword(encoder.encode(b.get("password")));
    u.setRole(b.getOrDefault("role","KATIBU").toUpperCase()); u.setGroupName(b.getOrDefault("groupName","KIKUNDI 1").toUpperCase());
    users.save(u); return ResponseEntity.ok(Map.of("message","Umejisajili"));
  }
  @PostMapping("/login") public ResponseEntity<?> login(@RequestBody Map<String,String> b){
    var opt=users.findByPhone(b.get("phone"));
    if(opt.isEmpty() || !encoder.matches(b.get("password"), opt.get().getPassword())) return ResponseEntity.status(401).body(Map.of("error","Simu au password si sahihi"));
    User u=opt.get(); String token=jwt.generateToken(u.getPhone(), u.getRole(), u.getFullName(), u.getGroupName());
    return ResponseEntity.ok(Map.of("token",token,"user",Map.of("fullName",u.getFullName(),"phone",u.getPhone(),"role",u.getRole(),"groupName",u.getGroupName())));
  }
}

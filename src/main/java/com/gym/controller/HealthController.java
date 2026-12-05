package com.gym.controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class HealthController {
  @GetMapping("/ping")
  public Map<String,String> ping1(){ return Map.of("status","OK"); }

  @GetMapping("/api/auth/ping")
  public Map<String,String> ping2(){ return Map.of("status","OK"); }

  @GetMapping("/api/ping")
  public Map<String,String> ping3(){ return Map.of("status","OK"); }
}

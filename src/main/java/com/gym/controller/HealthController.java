package com.gym.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthController {

  // Hii ndio Render na Frontend wataitumia kuangalia kama backend iko Live
  @GetMapping("/ping")
  public Map<String, String> ping() {
    return Map.of("status", "OK");
  }

  @GetMapping("/api/ping")
  public Map<String, String> ping2() {
    return Map.of("status", "OK");
  }

  @GetMapping("/api/health")
  public Map<String, String> health() {
    return Map.of("status", "OK", "service", "gym-zanzibar");
  }
}

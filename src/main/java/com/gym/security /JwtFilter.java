package com.gym.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

  private final JwtUtil jwtUtil;
  public JwtFilter(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
    String h = req.getHeader("Authorization");
    if (h != null && h.startsWith("Bearer ")) {
      String token = h.substring(7);
      if (jwtUtil.isValid(token)) {
        String phone = jwtUtil.extractPhone(token);
        String role = jwtUtil.getRole(token);
        String group = jwtUtil.getGroupName(token);
        Long userId = jwtUtil.getUserId(token);
        var auth = new UsernamePasswordAuthenticationToken(phone, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        auth.setDetails(new JwtDetails(phone, role, group, userId));
        SecurityContextHolder.getContext().setAuthentication(auth);
        // Weka kwenye request ili Controllers ziweze kuisoma
        req.setAttribute("phone", phone);
        req.setAttribute("role", role);
        req.setAttribute("groupName", group);
        req.setAttribute("userId", userId);
      }
    }
    chain.doFilter(req, res);
  }

  // Helper class ndogo ya kubeba data za token
  public record JwtDetails(String phone, String role, String groupName, Long userId) {}
}

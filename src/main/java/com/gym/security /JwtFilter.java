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

  public JwtFilter(JwtUtil jwtUtil) {
    this.jwtUtil = jwtUtil;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {

    String h = req.getHeader("Authorization");
    if (h != null && h.startsWith("Bearer ")) {
      String token = h.substring(7);
      if (jwtUtil.validate(token)) {
        String phone = jwtUtil.extractPhone(token);
        String role = jwtUtil.getRole(token);
        String group = jwtUtil.getGroupName(token);
        // Tunaweka phone kama principal, role kama authority
        // Group tunaiweka kwenye request attribute ili controllers wai-tumie kama wanataka
        req.setAttribute("groupName", group);
        req.setAttribute("phone", phone);
        String authRole = (role == null || role.isEmpty()) ? "USER" : role;
        var auth = new UsernamePasswordAuthenticationToken(
          phone, null, List.of(new SimpleGrantedAuthority("ROLE_" + authRole))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
      }
    }
    chain.doFilter(req, res);
  }
}

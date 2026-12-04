package com.gym.security;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
@Component
public class JwtFilter extends OncePerRequestFilter {
  @Autowired private JwtUtil jwtUtil;
  @Override protected boolean shouldNotFilter(HttpServletRequest req){ String p=req.getServletPath(); return p.startsWith("/api/auth/"); }
  @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
    String h=req.getHeader("Authorization");
    if(h!=null && h.startsWith("Bearer ")){
      String token=h.substring(7);
      try{ if(jwtUtil.validate(token)){
        String phone=jwtUtil.getPhone(token); String role=jwtUtil.getRole(token);
        String roleName=role==null?"MEMBER":role; if(!roleName.startsWith("ROLE_")) roleName="ROLE_"+roleName;
        UsernamePasswordAuthenticationToken auth=new UsernamePasswordAuthenticationToken(phone,null,List.of(new SimpleGrantedAuthority(roleName)));
        auth.setDetails(jwtUtil.getGroupName(token));
        SecurityContextHolder.getContext().setAuthentication(auth);
      }}catch(Exception e){}
    }
    chain.doFilter(req,res);
  }
}

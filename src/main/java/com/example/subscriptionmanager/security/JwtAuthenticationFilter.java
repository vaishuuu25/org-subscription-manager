package com.example.subscriptionmanager.security;

import com.example.subscriptionmanager.user.Role;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    JwtUtil jwtUtil;
    public JwtAuthenticationFilter(JwtUtil jwtUtil){
        this.jwtUtil=jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String bearerToken=request.getHeader("Authorization");
        if(bearerToken!=null && bearerToken.startsWith("Bearer ")) {
            String token=bearerToken.substring(7);
            try
            {
                Long userId = jwtUtil.extractUserId(token);
                Long organisationId = jwtUtil.extractOrganisationId(token);
                Role role = jwtUtil.extractRole(token);

                AuthenticatedUser principal=new AuthenticatedUser(userId,organisationId,role);
                UsernamePasswordAuthenticationToken authentication=new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_"+role.name()))
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            catch(JwtException ex){}
        }
        filterChain.doFilter(request,response);
    }
}

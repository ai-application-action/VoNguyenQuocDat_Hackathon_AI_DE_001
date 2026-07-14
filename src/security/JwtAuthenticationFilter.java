package com.rikkei.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";
    private final HandlerExceptionResolver resolver;

    /**
     * Injecting HandlerExceptionResolver to delegate filter-level exceptions
     * to Spring MVC's Centralized Global Exception Handler (@ControllerAdvice).
     */
    @Autowired
    public JwtAuthenticationFilter(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) 
            throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            try {
                String username = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
                    
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Logic set Authentication vào SecurityContext (đã rút gọn)
                }
            } catch (JwtException ex) {
                // Catch all JWT exceptions (Expired, Malformed, Signature, etc.)
                // Delegate handling to the Global Exception Handler via the HandlerExceptionResolver
                resolver.resolveException(request, response, null, ex);
                return; // Stop filter chain execution on authentication failure
            }
        }
        
        filterChain.doFilter(request, response);
    }
}

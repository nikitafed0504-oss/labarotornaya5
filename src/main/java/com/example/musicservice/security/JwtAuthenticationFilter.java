package com.example.musicservice.security;

import com.example.musicservice.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        log.info("🎯 JWT Filter: Processing {} {}", request.getMethod(), requestURI);

        // Логируем Authorization header
        String authHeader = request.getHeader("Authorization");
        log.info("🔑 Authorization header: {}", authHeader);

        String jwt = null;

        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            log.info("✅ JWT extracted, length: {}", jwt.length());
            log.info("✅ JWT first 30 chars: {}...", jwt.substring(0, Math.min(30, jwt.length())));
        } else {
            log.info("❌ No Bearer token found in Authorization header");
        }

        if (StringUtils.hasText(jwt)) {
            try {
                log.info("🔍 Validating JWT...");
                boolean isValid = jwtTokenProvider.validateToken(jwt);
                log.info("✅ JWT validation result: {}", isValid);

                if (isValid) {
                    String username = jwtTokenProvider.getUsername(jwt);
                    log.info("👤 Username from JWT: {}", username);

                    boolean isAccessToken = jwtTokenProvider.isAccessToken(jwt);
                    log.info("🎫 Is access token: {}", isAccessToken);

                    if (isAccessToken) {
                        UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        log.info("🔓 Authentication SUCCESS for user: {}", username);
                    } else {
                        log.warn("⚠️ Token is not an access token");
                    }
                }
            } catch (Exception e) {
                log.error("💥 Error in JWT filter: {}", e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
package com.example.leave_management_system.Security;

import com.example.leave_management_system.Services.ITokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Security filter for token-based authentication.
 * Uses TokenService to parse and validate tokens (Separation of Concerns).
 */
@Component
@RequiredArgsConstructor
public class SimpleTokenFilter extends OncePerRequestFilter {

    private final ITokenService tokenService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Extract token from "Bearer TOKEN" format
            String token = authHeader.substring(7); // Removes "Bearer "

            // Validate token format using TokenService
            if (!tokenService.isValidTokenFormat(token)) {
                filterChain.doFilter(request, response);
                return;
            }

            // Extract username and role using TokenService
            String username = tokenService.extractUsername(token);
            String role = tokenService.extractRole(token);

            // Create authentication object
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    username, // Principal is the username
                    null,
                    Collections.singletonList(new SimpleGrantedAuthority(role))
            );

            // Set authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception e) {
            // If token parsing fails, clear the context and continue
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
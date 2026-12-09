package com.smartcampus.lostfound.security;

import com.smartcampus.lostfound.model.User;
import com.smartcampus.lostfound.repository.UserRepository;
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

/**
 * Runs once for every HTTP request.
 * If the request has the header "Authorization: Bearer <token>" and the token is valid,
 * the matching user is put into Spring Security's context, so controllers know who is calling.
 * If there is no token (or it is invalid) the request continues as anonymous;
 * SecurityConfig then decides if anonymous access is allowed for that URL.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            Long userId = jwtService.extractUserId(header.substring(7));
            if (userId != null) {
                userRepository.findById(userId)
                        .filter(User::isEnabled) // blocked users are treated as logged out
                        .ifPresent(this::authenticate);
            }
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(User user) {
        // Role ADMIN becomes authority "ROLE_ADMIN", which .hasRole("ADMIN") checks for
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        var authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}

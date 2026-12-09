package com.smartcampus.lostfound.service;

import com.smartcampus.lostfound.dto.AuthDtos.AuthResponse;
import com.smartcampus.lostfound.dto.AuthDtos.LoginRequest;
import com.smartcampus.lostfound.dto.AuthDtos.RegisterRequest;
import com.smartcampus.lostfound.dto.AuthDtos.UserDto;
import com.smartcampus.lostfound.exception.ApiException;
import com.smartcampus.lostfound.model.Role;
import com.smartcampus.lostfound.model.User;
import com.smartcampus.lostfound.repository.UserRepository;
import com.smartcampus.lostfound.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registration and login. Both return a JWT token that the frontend stores. */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered");
        }
        User user = new User(request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), Role.USER);
        userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user), UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        // BCrypt hashes the typed password and compares it with the stored hash
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!user.isEnabled()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your account has been blocked by an administrator");
        }
        return new AuthResponse(jwtService.generateToken(user), UserDto.from(user));
    }
}

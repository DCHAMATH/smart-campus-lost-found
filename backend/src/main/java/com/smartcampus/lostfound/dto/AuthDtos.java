package com.smartcampus.lostfound.dto;

import com.smartcampus.lostfound.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Request/response objects (DTOs) for authentication.
 * Java records = small immutable classes; Jackson converts them to/from JSON automatically.
 */
public final class AuthDtos {

    private AuthDtos() {
    }

    /** Body of POST /api/auth/register */
    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(max = 100, message = "Full name is too long")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Email is not valid")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must have at least 6 characters")
            String password) {
    }

    /** Body of POST /api/auth/login */
    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password) {
    }

    /** Public view of a user (never contains the password hash). */
    public record UserDto(Long id, String fullName, String email, String role, boolean enabled,
                          LocalDateTime createdAt) {

        public static UserDto from(User user) {
            return new UserDto(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(),
                    user.isEnabled(), user.getCreatedAt());
        }
    }

    /** Response of login/register: the JWT token + who is logged in. */
    public record AuthResponse(String token, UserDto user) {
    }
}

package com.smartcampus.lostfound.security;

import com.smartcampus.lostfound.model.Role;
import com.smartcampus.lostfound.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private final JwtService jwtService =
            new JwtService("test-secret-key-that-is-at-least-32-characters-long", 1);

    @Test
    void tokenContainsTheUserId() {
        String token = jwtService.generateToken(userWithId(42L));

        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        JwtService otherServer = new JwtService("another-secret-key-that-is-also-32-characters", 1);

        String forgedToken = otherServer.generateToken(userWithId(42L));

        assertThat(jwtService.extractUserId(forgedToken)).isNull();
    }

    @Test
    void garbageTokenIsRejected() {
        assertThat(jwtService.extractUserId("not-a-real-token")).isNull();
    }

    private User userWithId(Long id) {
        User user = new User("Test", "test@campus.lv", "hash", Role.USER);
        ReflectionTestUtils.setField(user, "id", id); // normally the database sets the id
        return user;
    }
}

package com.smartcampus.lostfound.repository;

import com.smartcampus.lostfound.model.Role;
import com.smartcampus.lostfound.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA generates the SQL for these methods from their names,
 * e.g. findByEmailIgnoreCase -> SELECT * FROM users WHERE LOWER(email) = LOWER(?)
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRole(Role role);

    List<User> findAllByOrderByCreatedAtDesc();
}

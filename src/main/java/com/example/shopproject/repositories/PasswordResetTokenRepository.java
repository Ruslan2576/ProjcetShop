package com.example.shopproject.repositories;

import com.example.shopproject.models.PasswordResetToken;
import com.example.shopproject.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    void deleteByUser(User user);
}

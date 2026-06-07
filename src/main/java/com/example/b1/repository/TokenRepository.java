package com.example.b1.repository;

import com.example.b1.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenValue(String tokenValue);
    List<Token> findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(Long employeeId);
}
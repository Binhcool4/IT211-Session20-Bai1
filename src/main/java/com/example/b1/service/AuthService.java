package com.example.b1.service;

import com.example.b1.entity.Employee;
import com.example.b1.entity.Role;
import com.example.b1.entity.Token;
import com.example.b1.repository.EmployeeRepository;
import com.example.b1.repository.RoleRepository;
import com.example.b1.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    @Transactional
    public Map<String, String> login(String username, String password) {
        Employee employee = employeeRepository.findByUsername(username).orElseGet(() -> {
            Role userRole = roleRepository.findByName("ROLE_USER").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
            return employeeRepository.save(Employee.builder().username(username).password(password).active(true).roles(Set.of(userRole)).build());
        });

        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);

        revokeAllUserTokens(employee.getId());

        saveToken(employee, accessToken, "ACCESS");
        saveToken(employee, refreshToken, "REFRESH");

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    @Transactional
    public Map<String, String> refresh(String refreshToken) {
        Token tokenEntity = tokenRepository.findByTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Token khong ton tai"));

        if (tokenEntity.isRevoked() || tokenEntity.isExpired()) {
            throw new RuntimeException("Refresh Token da bi thu hoi hoac het han");
        }

        Employee employee = tokenEntity.getEmployee();
        String newAccessToken = jwtService.generateAccessToken(employee);
        saveToken(employee, newAccessToken, "ACCESS");

        return Map.of("accessToken", newAccessToken);
    }

    @Transactional
    public void logout(String username) {
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User khong ton tai"));
        revokeAllUserTokens(employee.getId());
    }

    private void saveToken(Employee employee, String tokenValue, String type) {
        tokenRepository.save(Token.builder()
                .employee(employee)
                .tokenValue(tokenValue)
                .tokenType(type)
                .expired(false)
                .revoked(false)
                .build());
    }

    private void revokeAllUserTokens(Long employeeId) {
        List<Token> validTokens = tokenRepository.findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(employeeId);
        if (validTokens.isEmpty()) return;

        List<Token> updatedTokens = validTokens.stream()
                .peek(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                })
                .collect(Collectors.toList());

        tokenRepository.saveAll(updatedTokens);
    }
}
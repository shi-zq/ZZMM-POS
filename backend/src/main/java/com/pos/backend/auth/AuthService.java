package com.pos.backend.auth;

import com.pos.backend.Records.AccountProfile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private static final int MAX_USERNAME_LENGTH = 50;
    private final AuthRepository authRepository;

    public AuthService(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public AccountProfile authenticate(String username) {
        validateUsername(username);
        return authRepository.findByUsername(username)
                .orElseThrow(IllegalArgumentException::new);
    }

    public boolean createEmployee(AccountProfile operator, String username) {
        if (operator == null || !"MANAGER".equals(operator.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only managers can create employees");
        }

        validateUsername(username);
        return authRepository.insertEmployee(username);
    }

    private void validateUsername(String username) {
        if (username == null || username.isBlank() || username.indexOf(0) >= 0
                || username.codePointCount(0, username.length()) > MAX_USERNAME_LENGTH) {
            throw new IllegalArgumentException("Invalid username");
        }
    }
}

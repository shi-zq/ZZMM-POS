package com.pos.backend.auth;

import com.pos.backend.Records.AccountProfile;
import com.pos.backend.Records.UsernameRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private static final String ACCOUNT_SESSION_KEY = "account";
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AccountProfile> login(@RequestBody UsernameRequest body, HttpServletRequest request) {
        // A failed account switch must not leave the previous cashier signed in.
        invalidateSession(request);
        AccountProfile account;
        try {
            account = authService.authenticate(body.username());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        request.getSession().setAttribute(ACCOUNT_SESSION_KEY, account);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/auth/me")
    public ResponseEntity<AccountProfile> currentAccount(HttpServletRequest request) {
        AccountProfile account = getSessionAccount(request);
        if (account == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(account);
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        invalidateSession(request);
        return ResponseEntity.noContent().build();
    }

    private void invalidateSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @PostMapping("/employees")
    public ResponseEntity<Void> createEmployee(@RequestBody UsernameRequest body, HttpServletRequest request) {
        AccountProfile operator = getSessionAccount(request);
        if (operator == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            boolean created = authService.createEmployee(operator, body.username());
            if (!created) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Void> handleDatabaseError(DataAccessException ex, HttpServletRequest request) {
        logger.error("Database failure on {} {} ({})", request.getMethod(),
                request.getRequestURI(), ex.getClass().getSimpleName());
        if (ex instanceof DataAccessResourceFailureException) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
        return ResponseEntity.internalServerError().build();
    }

    private AccountProfile getSessionAccount(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (AccountProfile) session.getAttribute(ACCOUNT_SESSION_KEY);
    }
}

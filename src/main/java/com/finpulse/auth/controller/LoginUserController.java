package com.finpulse.auth.controller;

import com.finpulse.auth.dto.LoginUserDto;
import com.finpulse.auth.service.ILoginUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for user login endpoints.
 * Exposes user authentication API.
 */
@RestController
@RequestMapping("/api/auth")
public class LoginUserController {

    private final ILoginUserService loginUserService;

    @Autowired
    public LoginUserController(ILoginUserService loginUserService) {
        this.loginUserService = loginUserService;
    }

    /**
     * Authenticate user and return a JWT token on successful login.
     *
     * @param loginUserDto the user login credentials (email and password)
     * @return ResponseEntity with JWT token on success or error message on failure
     */
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@Valid @RequestBody LoginUserDto loginUserDto) {
        try {
            String result = loginUserService.loginUser(loginUserDto);

            // If result contains error messages, return unauthorized
            if (result.contains("Email is required") || result.contains("Password is required") ||
                result.contains("Invalid email or password")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
            }

            // Success - return OK status with JWT token
            return ResponseEntity.status(HttpStatus.OK).body("Login successful. Token: " + result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during login");
        }
    }
}

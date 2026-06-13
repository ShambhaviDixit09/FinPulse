package com.finpulse.auth.controller;

import com.finpulse.auth.dto.RegisterUserDto;
import com.finpulse.auth.service.IRegisterUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for user registration endpoints.
 * Exposes user registration API.
 */
@RestController
@RequestMapping("/api/auth")
public class RegisterUserController {

    private final IRegisterUserService registerUserService;

    @Autowired
    public RegisterUserController(IRegisterUserService registerUserService) {
        this.registerUserService = registerUserService;
    }

    /**
     * Register a new user.
     *
     * @param registerUserDto the user registration data
     * @return ResponseEntity with user ID on success or error message on failure
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody RegisterUserDto registerUserDto) {
        try {
            String result = registerUserService.registerUser(registerUserDto);

            // If result is empty or contains "Email already in use", return bad request
            if (result.isEmpty() || result.contains("Email already in use")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result.isEmpty() ? "Registration failed" : result);
            }

            // Success - return created status with JWT token
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully. Token: " + result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during registration");
        }
    }
}

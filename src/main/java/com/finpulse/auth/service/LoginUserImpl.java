package com.finpulse.auth.service;

import com.finpulse.auth.dto.LoginUserDto;
import com.finpulse.auth.etity.FinPulseAuthEntity;
import com.finpulse.auth.repository.IFinPulseAuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.finpulse.security.JwtUtil;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginUserImpl implements ILoginUserService {

    private final IFinPulseAuthRepository finPulseAuthRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Autowired
    public LoginUserImpl(IFinPulseAuthRepository finPulseAuthRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.finPulseAuthRepository = finPulseAuthRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public String loginUser(LoginUserDto loginUserDto) {
        // Validate input
        if (loginUserDto == null) {
            throw new IllegalArgumentException("loginUserDto must not be null");
        }

        if (loginUserDto.getEmail() == null || loginUserDto.getEmail().isBlank()) {
            return "Email is required";
        }

        if (loginUserDto.getPassword() == null || loginUserDto.getPassword().isBlank()) {
            return "Password is required";
        }

        // Find user by email
        Optional<FinPulseAuthEntity> userOptional = finPulseAuthRepository.findByEmail(loginUserDto.getEmail());

        if (userOptional.isEmpty()) {
            return "Invalid email or password";
        }

        FinPulseAuthEntity user = userOptional.get();

        // Compare the provided password with the stored hashed password using BCrypt
        if (!passwordEncoder.matches(loginUserDto.getPassword(), user.getPassword())) {
            return "Invalid email or password";
        }

        // Login successful - generate JWT token and return it
        String token = jwtUtil.generateToken(user.getEmail(), user.getId());
        return token;
    }
}

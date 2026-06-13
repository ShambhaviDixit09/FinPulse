package com.finpulse.auth.service;

import com.finpulse.auth.dto.RegisterUserDto;
import com.finpulse.auth.etity.FinPulseAuthEntity;
import com.finpulse.auth.repository.IFinPulseAuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.finpulse.security.JwtUtil;
import org.springframework.stereotype.Service;

@Service
public class RegisterUserImpl implements IRegisterUserService {

    private final IFinPulseAuthRepository finPulseAuthRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Autowired
    public RegisterUserImpl(IFinPulseAuthRepository finPulseAuthRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.finPulseAuthRepository = finPulseAuthRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public String registerUser(RegisterUserDto registerUserDto) {
        // basic check - do not allow duplicate emails
        if (registerUserDto == null) {
            throw new IllegalArgumentException("registerUserDto must not be null");
        }

        if (finPulseAuthRepository.existsByEmail(registerUserDto.getEmail())) {
            return "Email already in use";
        }

        // Hash the password using BCrypt before storing
        String hashedPassword = passwordEncoder.encode(registerUserDto.getPassword());

        FinPulseAuthEntity entity = FinPulseAuthEntity.builder()
                .email(registerUserDto.getEmail())
                .password(hashedPassword)
                .firstName(registerUserDto.getFirstName())
                .lastName(registerUserDto.getLastName())
                .build();

        FinPulseAuthEntity saved = finPulseAuthRepository.save(entity);
        if (saved.getId() != null) {
            // Generate JWT token for the newly registered user
            String token = jwtUtil.generateToken(saved.getEmail(), saved.getId());
            return token;
        }

        return "";
    }
}

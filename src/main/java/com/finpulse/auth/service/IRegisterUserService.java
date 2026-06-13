package com.finpulse.auth.service;

import com.finpulse.auth.dto.RegisterUserDto;

/**
 * Service interface for user registration operations.
 */
public interface IRegisterUserService {
    String registerUser(RegisterUserDto registerUserDto);
}

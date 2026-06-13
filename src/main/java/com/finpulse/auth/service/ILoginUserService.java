package com.finpulse.auth.service;

import com.finpulse.auth.dto.LoginUserDto;
import com.finpulse.auth.dto.RegisterUserDto;

public interface ILoginUserService {
    String loginUser(LoginUserDto registerUserDto);
}

package com.epam.gymapp.service;

import com.epam.gymapp.dto.rest.ChangePasswordDto;
import com.epam.gymapp.dto.rest.LoginDto;

public interface AuthService {
    void changePassword(ChangePasswordDto dto);
    void loginUser(LoginDto dto);
    void authenticate(String username, String password);
}

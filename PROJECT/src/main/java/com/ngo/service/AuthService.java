package com.ngo.service;

import com.ngo.dto.request.LoginRequest;
import com.ngo.dto.request.RegisterRequest;
import com.ngo.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}

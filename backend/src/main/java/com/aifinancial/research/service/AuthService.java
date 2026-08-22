package com.aifinancial.research.service;

import com.aifinancial.research.dto.auth.AuthResponse;
import com.aifinancial.research.dto.auth.LoginRequest;
import com.aifinancial.research.dto.auth.RegisterRequest;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse register(RegisterRequest request);
}

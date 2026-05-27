package com.gym.service;

import com.gym.dto.LoginRequest;
import com.gym.dto.LoginResponse;

public interface PublicService {
    LoginResponse login(LoginRequest request);
}

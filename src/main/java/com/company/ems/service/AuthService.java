package com.company.ems.service;

import com.company.ems.dto.AuthPayload;
import com.company.ems.dto.LoginInput;
import com.company.ems.dto.RegisterInput;

public interface AuthService {

    AuthPayload login(LoginInput input);

    AuthPayload register(RegisterInput input);
}

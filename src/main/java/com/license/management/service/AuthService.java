package com.license.management.service;

import com.license.management.dto.request.AdminLoginRequest;
import com.license.management.dto.request.CustomerLoginRequest;
import com.license.management.dto.request.CustomerSignupRequest;
import com.license.management.dto.response.LoginResponse;
import com.license.management.dto.response.SDKAuthResponse;

public interface AuthService {
	LoginResponse adminLogin(AdminLoginRequest request);
	LoginResponse customerLogin(CustomerLoginRequest request);
	LoginResponse customerSignup(CustomerSignupRequest request);
	SDKAuthResponse sdkLogin(CustomerLoginRequest request);
	SDKAuthResponse sdkSignup(CustomerSignupRequest request);
}


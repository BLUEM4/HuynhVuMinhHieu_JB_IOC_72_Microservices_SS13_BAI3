package com.rikkei.identityservice.controller;

import com.rikkei.identityservice.dto.LoginRequest;
import com.rikkei.identityservice.dto.LoginResponse;
import com.rikkei.identityservice.dto.RegisterRequest;
import com.rikkei.identityservice.dto.RegisterResponse;
import com.rikkei.identityservice.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public RegisterResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/test-token")
    public String testToken(@RequestParam String username) {
        return authService.generateTestToken(username);
    }

    /**
     * Bai 3: dang nhap. Thanh cong -> 200 OK kem JWT.
     * That bai -> GlobalExceptionHandler bat BadCredentialsException,
     * tra ve 401 Unauthorized voi thong bao "Bad credentials".
     */
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        String token = authService.login(request);
        return new LoginResponse(token);
    }
}

package com.rikkei.identityservice.service;

import com.rikkei.identityservice.dto.LoginRequest;
import com.rikkei.identityservice.dto.RegisterRequest;
import com.rikkei.identityservice.dto.RegisterResponse;
import com.rikkei.identityservice.entity.User;
import com.rikkei.identityservice.repository.UserRepository;
import com.rikkei.identityservice.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public RegisterResponse register(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : "USER");

        User saved = userRepository.save(user);
        return new RegisterResponse(saved.getId(), saved.getUsername(), saved.getRole());
    }

    public String generateTestToken(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Khong tim thay user: " + username));
        return jwtUtil.generateToken(user);
    }

    /**
     * Bai 3: xac thuc dang nhap.
     * - Tim user theo username. Neu KHONG ton tai -> nem BadCredentialsException
     *   (thong bao chung chung, khong duoc lo "khong tim thay user").
     * - Neu ton tai, dung passwordEncoder.matches(rawPassword, hashedPassword)
     *   de doi soat - TUYET DOI khong dung == hay equals() de so sanh.
     * - Neu sai mat khau -> cung nem BadCredentialsException voi thong bao
     *   chung chung nhu tren.
     * - Neu dung -> tao va tra ve JWT.
     */
    public String login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Bad credentials");
        }

        return jwtUtil.generateToken(user);
    }
}

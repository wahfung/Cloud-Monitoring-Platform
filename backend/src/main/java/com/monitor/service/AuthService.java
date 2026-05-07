package com.monitor.service;

import com.monitor.dto.LoginRequest;
import com.monitor.dto.LoginResponse;
import com.monitor.entity.User;
import com.monitor.repository.UserRepository;
import com.monitor.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> {
                logger.warn("Login attempt with non-existent username: {}", request.getUsername());
                return new RuntimeException("用户名或密码错误");
            });

        if (!user.getEnabled()) {
            logger.warn("Login attempt with disabled account: {}", request.getUsername());
            throw new RuntimeException("账户已被禁用");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            logger.warn("Login attempt with wrong password for user: {}", request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        String token = tokenProvider.generateToken(user.getUsername());
        logger.info("User logged in successfully: {}", user.getUsername());

        return new LoginResponse(
            token,
            user.getUsername(),
            user.getNickname(),
            user.getRole(),
            user.getAvatarUrl()
        );
    }

    public User getCurrentUser(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}

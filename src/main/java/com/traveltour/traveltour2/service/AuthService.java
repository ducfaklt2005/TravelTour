package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.dto.response.ApiResponse;
import com.traveltour.traveltour2.dto.user.request.LoginRequest;
import com.traveltour.traveltour2.dto.user.request.LogoutRequest;
import com.traveltour.traveltour2.dto.user.request.RefreshTokenRequest;
import com.traveltour.traveltour2.dto.user.request.RegisterRequest;
import com.traveltour.traveltour2.dto.user.response.AuthResponse;
import com.traveltour.traveltour2.dto.user.response.UserResponse;
import com.traveltour.traveltour2.entity.RefreshToken;
import com.traveltour.traveltour2.entity.User;
import com.traveltour.traveltour2.exception.DuplicateResourceException;
import com.traveltour.traveltour2.exception.ResourceNotFoundException;
import com.traveltour.traveltour2.repository.UserRepository;
import com.traveltour.traveltour2.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private BlackListTokenService blackListTokenService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private OtpService otpService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(User.Role.USER);
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        // Generate JWT token and refresh token
        String token = jwtTokenProvider.generateTokenFromUsername(savedUser.getUsername());
        String refreshToken = refreshTokenService.createRefreshToken(savedUser.getId()).getToken();

        return new AuthResponse(token, refreshToken, UserResponse.fromEntity(savedUser));
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtTokenProvider.generateToken(authentication);

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", request.getUsername()));

        // Generate refresh token
        String refreshToken = refreshTokenService.createRefreshToken(user.getId()).getToken();

        return new AuthResponse(token, refreshToken, UserResponse.fromEntity(user));
    }

    public ApiResponse logout(String token) {
        blackListTokenService.blackListToken(token, jwtTokenProvider.getTimeLeft(token));
        return new ApiResponse<>(true, "Logout Success", null);
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        RefreshToken refreshToken = refreshTokenService.findByToken(requestRefreshToken);
        refreshToken = refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();
        String newAccessToken = jwtTokenProvider.generateTokenFromUsername(user.getUsername());

        return AuthResponse.builder()
                .token(newAccessToken)
                .refreshToken(requestRefreshToken)
                .user(UserResponse.fromEntity(user))
                .build();
    }

    @Transactional
    public AuthResponse loginWithOtp(String email, String otpCode) {
        boolean isValid = otpService.verifyOtp(email, otpCode, "LOGIN");

        if (!isValid) {
            throw new RuntimeException("Invalid or expired OTP code");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        if (!user.isEnabled()) {
            throw new RuntimeException("User account is disabled");
        }

        String token = jwtTokenProvider.generateTokenFromUsername(user.getUsername());
        String refreshToken = refreshTokenService.createRefreshToken(user.getId()).getToken();

        return new AuthResponse(token, refreshToken, UserResponse.fromEntity(user));
    }

    public void sendOtpForLogin(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        if (!user.isEnabled()) {
            throw new RuntimeException("User account is disabled");
        }

        otpService.generateAndSendOtp(email, "LOGIN");
    }
}

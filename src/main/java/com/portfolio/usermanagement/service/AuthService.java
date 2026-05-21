package com.portfolio.usermanagement.service;

import com.portfolio.usermanagement.dto.request.LoginRequest;
import com.portfolio.usermanagement.dto.request.RegisterRequest;
import com.portfolio.usermanagement.dto.response.AuthResponse;
import com.portfolio.usermanagement.dto.response.UserResponse;
import com.portfolio.usermanagement.entity.User;
import com.portfolio.usermanagement.exception.DuplicateResourceException;
import com.portfolio.usermanagement.repository.UserRepository;
import com.portfolio.usermanagement.security.JwtService;
import com.portfolio.usermanagement.websocket.NotificationEvent;
import com.portfolio.usermanagement.websocket.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final NotificationService notificationService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUserEmail(request.getUserEmail())) {
            throw new DuplicateResourceException("Email already in use: " + request.getUserEmail());
        }
        if (request.getUserPhone() != null && userRepository.existsByUserPhone(request.getUserPhone())) {
            throw new DuplicateResourceException("Phone number already in use: " + request.getUserPhone());
        }

        User user = User.builder()
                .userFirstname(request.getUserFirstname())
                .userSurname(request.getUserSurname())
                .userEmail(request.getUserEmail())
                .userPhone(request.getUserPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        User saved = userRepository.save(user);
        UserDetails userDetails = userDetailsService.loadUserByUsername(saved.getUserEmail());
        String token = jwtService.generateToken(userDetails);

        // Broadcast new user notification to all connected WebSocket clients
        notificationService.broadcast(NotificationEvent.userCreated(
                saved.getUserId().toString(),
                saved.getUserFirstname() + " " + saved.getUserSurname()
        ));

        return AuthResponse.of(token, UserResponse.from(saved));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUserEmail(), request.getPassword())
        );

        User user = userRepository.findByUserEmail(request.getUserEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUserEmail());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.of(token, UserResponse.from(user));
    }
}

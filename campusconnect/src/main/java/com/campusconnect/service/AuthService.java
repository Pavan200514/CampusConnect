package com.campusconnect.service;

import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.dto.UserResponse;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.campusconnect.dto.AuthResponse;
import com.campusconnect.dto.LoginRequest;
import com.campusconnect.service.JwtService;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
        this.jwtService = jwtService;
    }
    public UserResponse register(RegisterRequest request){
        String email=request.getEmail().trim().toLowerCase();
        if(userRepository.findByEmail(email).isPresent()){
            throw new IllegalArgumentException("Email is already registered");
        }
        User user=new User();
        user.setName(request.getName());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole("STUDENT");

        User savedUser=userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }
    public AuthResponse login(LoginRequest request){
        String email=request.getEmail().trim().toLowerCase();
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->
                        new IllegalArgumentException("Invalid email or password"));
        if(!passwordEncoder.matches(
                request.getPassword(),user.getPasswordHash())){
            throw new IllegalArgumentException("Invalid email or password");
        }
        String token=jwtService.generateToken(user.getEmail());
        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}


package com.campusconnect.service;

import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.dto.LoginRequest;
import com.campusconnect.dto.UserResponse;
import com.campusconnect.dto.AuthResponse;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerSuccessfully() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Rahul");
        request.setEmail(" Rahul@Gmail.com ");
        request.setPassword("password123");

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        UserResponse result = authService.register(request);

        assertNotNull(result);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("Rahul", savedUser.getName());
        assertEquals("rahul@gmail.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPasswordHash());
        assertEquals("STUDENT", savedUser.getRole());

        verify(passwordEncoder).encode("password123");
    }

    @Test
    void registrationFailsWhenEmailAlreadyExists() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Rahul");
        request.setEmail("rahul@gmail.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(new User()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertEquals(
                "Email is already registered",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void loginSuccessfully() {

        LoginRequest request = new LoginRequest();
        request.setEmail(" RAHUL@GMAIL.COM ");
        request.setPassword("password123");

        User user = new User();
        user.setId(1L);
        user.setName("Rahul");
        user.setEmail("rahul@gmail.com");
        user.setPasswordHash("encodedPassword");
        user.setRole("STUDENT");

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("rahul@gmail.com"))
                .thenReturn("fake-jwt-token");

        AuthResponse result = authService.login(request);

        assertNotNull(result);

        verify(passwordEncoder).matches(
                "password123", "encodedPassword"
        );

        verify(jwtService).generateToken("rahul@gmail.com");
    }

    @Test
    void loginFailsWithIncorrectPassword() {

        LoginRequest request = new LoginRequest();
        request.setEmail("rahul@gmail.com");
        request.setPassword("wrongPassword");

        User user = new User();
        user.setEmail("rahul@gmail.com");
        user.setPasswordHash("encodedPassword");

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword", "encodedPassword"))
                .thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );

        verify(jwtService, never()).generateToken(anyString());
    }
}

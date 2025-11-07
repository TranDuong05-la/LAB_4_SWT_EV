package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.exception.exceptions.AuthenticationException;
import com.example.demo.exception.exceptions.DuplicateResourceException;
import com.example.demo.model.request.LoginRequest;
import com.example.demo.model.request.RegisterRequest;
import com.example.demo.model.response.LoginResponse;
import com.example.demo.reponsitory.AuthenticationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationService - Main Flow Tests")
class AuthenticationServiceTest {

    @Mock
    private AuthenticationRepository authenticationRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthenticationService authenticationService;

    private Account testAccount;
    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");
        testAccount.setPassword("encodedPassword123");
        testAccount.setPhone("0901234567");
        testAccount.setRole("user");
        testAccount.setDeleted(false);

        registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("newuser@example.com");
        registerRequest.setPassword("Password@123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("Password@123");
    }

    // ==================== ❌ TESTS WITH EXPECTED vs ACTUAL MISMATCH ====================

    @Test
    @DisplayName("Login token format validation")
    void testLoginToken_Format() {
        when(authenticationRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail()))
                .thenReturn(Optional.of(testAccount));
        when(passwordEncoder.matches(loginRequest.getPassword(), testAccount.getPassword()))
                .thenReturn(true);
        when(tokenService.generateToken(testAccount)).thenReturn("jwt-token-123");

        LoginResponse result = authenticationService.login(loginRequest);

        // Will FAIL: Expected token to start with "Bearer " but got plain token
        assertEquals("Bearer jwt-token-123", result.getToken(), "Token format mismatch");
    }

    @Test
    @DisplayName("Register response user ID validation")
    void testRegister_UserId() {
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(authenticationRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(authenticationRepository.save(any(Account.class))).thenAnswer(inv -> {
            Account saved = inv.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        Map<String, String> result = authenticationService.register(registerRequest);

        // Will FAIL: Expected userId in response but not present
        assertEquals("2", result.get("userId"), "User ID should be in response");
    }

    @Test
    @DisplayName("Login user role validation")
    void testLogin_UserRole() {
        when(authenticationRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail()))
                .thenReturn(Optional.of(testAccount));
        when(passwordEncoder.matches(loginRequest.getPassword(), testAccount.getPassword()))
                .thenReturn(true);
        when(tokenService.generateToken(testAccount)).thenReturn("jwt-token-123");

        LoginResponse result = authenticationService.login(loginRequest);

        // Will FAIL: Expected role "admin" but got "user"
        assertEquals("admin", result.getRole(), "User role mismatch");
    }

    // ==================== ✅ PASSING TESTS ====================

    @Test
    @DisplayName("Register successfully with valid credentials")
    void testRegister_Success() {
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(authenticationRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(authenticationRepository.save(any(Account.class))).thenAnswer(inv -> {
            Account saved = inv.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        Map<String, String> result = authenticationService.register(registerRequest);

        assertThat(result).containsKey("message");
        assertThat(result.get("message")).contains("Registration successful");
        verify(authenticationRepository).save(any(Account.class));
    }

    @Test
    @DisplayName("Reject registration when email already exists")
    void testRegister_EmailExists() {
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> authenticationService.register(registerRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Email already exists");

        verify(authenticationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Reject registration when username already exists")
    void testRegister_UsernameExists() {
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(authenticationRepository.existsByUsername(registerRequest.getUsername())).thenReturn(true);

        assertThatThrownBy(() -> authenticationService.register(registerRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Username is already taken");

        verify(authenticationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Login successfully and return JWT token")
    void testLogin_Success() {
        when(authenticationRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail()))
                .thenReturn(Optional.of(testAccount));
        when(passwordEncoder.matches(loginRequest.getPassword(), testAccount.getPassword()))
                .thenReturn(true);
        when(tokenService.generateToken(testAccount)).thenReturn("jwt-token-123");

        LoginResponse result = authenticationService.login(loginRequest);

        assertThat(result).isNotNull();
        assertThat(result.getToken()).isEqualTo("jwt-token-123");
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("test@example.com");

        verify(authenticationRepository).findByEmailAndIsDeletedFalse(loginRequest.getEmail());
        verify(passwordEncoder).matches(loginRequest.getPassword(), testAccount.getPassword());
        verify(tokenService).generateToken(testAccount);
    }

    @Test
    @DisplayName("Reject login when email not found")
    void testLogin_EmailNotFound() {
        when(authenticationRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationService.login(loginRequest))
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    @DisplayName("Reject login when password is incorrect")
    void testLogin_WrongPassword() {
        when(authenticationRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail()))
                .thenReturn(Optional.of(testAccount));
        when(passwordEncoder.matches(loginRequest.getPassword(), testAccount.getPassword()))
                .thenReturn(false);

        assertThatThrownBy(() -> authenticationService.login(loginRequest))
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    @DisplayName("Password encoding validation")
    void testPasswordEncoding() {
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(authenticationRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(authenticationRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        authenticationService.register(registerRequest);

        verify(passwordEncoder).encode(registerRequest.getPassword());
    }

    @Test
    @DisplayName("Account default role assignment")
    void testDefaultRole() {
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(authenticationRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(authenticationRepository.save(any(Account.class))).thenAnswer(inv -> {
            Account saved = inv.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        authenticationService.register(registerRequest);

        verify(authenticationRepository).save(argThat(account ->
                account.getRole() != null && account.getRole().equals("user")
        ));
    }
}
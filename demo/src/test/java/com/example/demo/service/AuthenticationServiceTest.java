package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.exception.exceptions.AuthenticationException;
import com.example.demo.exception.exceptions.DuplicateResourceException;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.model.request.LoginRequest;
import com.example.demo.model.request.RegisterRequest;
import com.example.demo.model.request.UpdateAccountRequest;
import com.example.demo.model.response.AccountResponse;
import com.example.demo.model.response.LoginResponse;
import com.example.demo.reponsitory.AuthenticationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationService Unit Tests")
class AuthenticationServiceTest {

    @Mock
    private AuthenticationRepository authenticationRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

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

    // ==================== REGISTER TESTS ====================

    @Test
    @DisplayName("Should register successfully with valid data")
    void testRegister_Success() {
        // Arrange
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(authenticationRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(authenticationRepository.save(any(Account.class))).thenAnswer(inv -> {
            Account saved = inv.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        // Act
        Map<String, String> result = authenticationService.register(registerRequest);

        // Assert
        assertThat(result).containsKey("message");
        assertThat(result.get("message")).contains("Registration successful");
        verify(authenticationRepository).save(any(Account.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void testRegister_EmailExists() {
        // Arrange
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.register(registerRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Email already exists");

        verify(authenticationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when username already exists")
    void testRegister_UsernameExists() {
        // Arrange
        when(authenticationRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(authenticationRepository.existsByUsername(registerRequest.getUsername())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.register(registerRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Username is already taken");

        verify(authenticationRepository, never()).save(any());
    }

    // ==================== LOGIN TESTS ====================

    @Test
    @DisplayName("Should login successfully with correct credentials")
    void testLogin_Success() {
        // Arrange
        when(authenticationRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail()))
                .thenReturn(Optional.of(testAccount));
        when(passwordEncoder.matches(loginRequest.getPassword(), testAccount.getPassword()))
                .thenReturn(true);
        when(tokenService.generateToken(testAccount)).thenReturn("jwt-token-123");

        // Act
        LoginResponse result = authenticationService.login(loginRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getToken()).isEqualTo("jwt-token-123");
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("test@example.com");  // Expect email
        // Hoặc kiểm tra cả 2:
        assertThat(result.getEmail()).isEqualTo("test@example.com");

        assertThat(result.getMessage()).contains("Login successful");

        verify(authenticationRepository).findByEmailAndIsDeletedFalse(loginRequest.getEmail());
        verify(passwordEncoder).matches(loginRequest.getPassword(), testAccount.getPassword());
        verify(tokenService).generateToken(testAccount);
    }

    @Test
    @DisplayName("Should throw exception when email not found")
    void testLogin_EmailNotFound() {
        // Arrange
        when(authenticationRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail()))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.login(loginRequest))
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    @DisplayName("Should throw exception when password is incorrect")
    void testLogin_WrongPassword() {
        // Arrange
        when(authenticationRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail()))
                .thenReturn(Optional.of(testAccount));
        when(passwordEncoder.matches(loginRequest.getPassword(), testAccount.getPassword()))
                .thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.login(loginRequest))
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("Invalid email or password");
    }

    // ==================== GET CURRENT ACCOUNT TESTS ====================

    @Test
    @DisplayName("Should get current account when authenticated")
    void testGetCurrentAccount_Success() {
        // Arrange
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(testAccount);

        // Act
        Account result = authenticationService.getCurrentAccount();

        // Assert
        assertThat(result).isEqualTo(testAccount);
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should throw exception when not authenticated")
    void testGetCurrentAccount_NotAuthenticated() {
        // Arrange
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.getCurrentAccount())
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("No authenticated user found");
    }

    @Test
    @DisplayName("Should get current account ID")
    void testGetCurrentAccountId_Success() {
        // Arrange
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(testAccount);

        // Act
        Long result = authenticationService.getCurrentAccountId();

        // Assert
        assertThat(result).isEqualTo(1L);
    }

    // ==================== LOAD USER BY USERNAME TESTS ====================

    @Test
    @DisplayName("Should load user by username (email)")
    void testLoadUserByUsername_Success() {
        // Arrange
        when(authenticationRepository.findByEmailAndIsDeletedFalse("test@example.com"))
                .thenReturn(Optional.of(testAccount));

        // Act
        var result = authenticationService.loadUserByUsername("test@example.com");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("test@example.com"); // Account.getUsername() returns email
    }

    @Test
    @DisplayName("Should throw UsernameNotFoundException when user not found")
    void testLoadUserByUsername_NotFound() {
        // Arrange
        when(authenticationRepository.findByEmailAndIsDeletedFalse("notfound@example.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.loadUserByUsername("notfound@example.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    // ==================== GET ALL ACCOUNTS TESTS ====================

    @Test
    @DisplayName("Should get all accounts")
    void testGetAllAccounts_Success() {
        // Arrange
        Account account2 = new Account();
        account2.setId(2L);
        account2.setUsername("user2");
        account2.setEmail("user2@example.com");

        when(authenticationRepository.findByIsDeletedFalse())
                .thenReturn(List.of(testAccount, account2));

        // Act
        List<AccountResponse> results = authenticationService.getAllAccounts();

        // Assert
        assertThat(results).hasSize(2);
        assertThat(results).extracting(AccountResponse::getUsername)
                .containsExactly("testuser", "user2");
    }

    // ==================== GET ACCOUNT BY ID TESTS ====================

    @Test
    @DisplayName("Should get account by ID")
    void testGetAccountById_Success() {
        // Arrange
        when(authenticationRepository.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(testAccount));

        // Act
        AccountResponse result = authenticationService.getAccountById(1L);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("Should throw exception when account not found by ID")
    void testGetAccountById_NotFound() {
        // Arrange
        when(authenticationRepository.findByIdAndIsDeletedFalse(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.getAccountById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Account not found");
    }

    // ==================== UPDATE ACCOUNT TESTS ====================

    @Test
    @DisplayName("Should update account successfully")
    void testUpdateAccount_Success() {
        // Arrange
        UpdateAccountRequest updateRequest = new UpdateAccountRequest();
        updateRequest.setUsername("updateduser");
        updateRequest.setPhone("0909999999");

        when(authenticationRepository.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(testAccount));
        when(authenticationRepository.existsByUsername("updateduser")).thenReturn(false);
        when(authenticationRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        AccountResponse result = authenticationService.updateAccount(1L, updateRequest);

        // Assert
        assertThat(result.getUsername()).isEqualTo("updateduser");
        verify(authenticationRepository).save(testAccount);
    }

    @Test
    @DisplayName("Should throw exception when updating to existing username")
    void testUpdateAccount_DuplicateUsername() {
        // Arrange
        UpdateAccountRequest updateRequest = new UpdateAccountRequest();
        updateRequest.setUsername("existinguser");

        when(authenticationRepository.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(testAccount));
        when(authenticationRepository.existsByUsername("existinguser")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.updateAccount(1L, updateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Username is already taken");
    }

    // ==================== DELETE ACCOUNT TESTS ====================

    @Test
    @DisplayName("Should delete account (soft delete)")
    void testDeleteAccount_Success() {
        // Arrange
        when(authenticationRepository.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(testAccount));
        when(authenticationRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        authenticationService.deleteAccount(1L);

        // Assert
        assertThat(testAccount.isDeleted()).isTrue();
        verify(authenticationRepository).save(testAccount);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent account")
    void testDeleteAccount_NotFound() {
        // Arrange
        when(authenticationRepository.findByIdAndIsDeletedFalse(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authenticationService.deleteAccount(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Account not found");
    }

    // ==================== SEARCH TESTS ====================

    @Test
    @DisplayName("Should search by username")
    void testSearchByUsername_Success() {
        // Arrange
        when(authenticationRepository.searchByUsername("test"))
                .thenReturn(List.of(testAccount));

        // Act
        List<AccountResponse> results = authenticationService.searchByUsername("test");

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getUsername()).isEqualTo("testuser");
    }

    // ==================== UPDATE ROLE TESTS ====================

    @Test
    @DisplayName("Should update account role")
    void testUpdateAccountRole_Success() {
        // Arrange
        when(authenticationRepository.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(testAccount));
        when(authenticationRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        AccountResponse result = authenticationService.updateAccountRole(1L, "admin");

        // Assert
        assertThat(testAccount.getRole()).isEqualTo("admin");
        verify(authenticationRepository).save(testAccount);
    }
}
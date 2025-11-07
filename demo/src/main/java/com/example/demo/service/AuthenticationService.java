package com.example.demo.service;
import com.example.demo.entity.Account;
import com.example.demo.exception.exceptions.DuplicateResourceException;
import com.example.demo.exception.exceptions.AuthenticationException;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.model.request.LoginRequest;
import com.example.demo.model.request.RegisterRequest;
import com.example.demo.model.request.UpdateAccountRequest;
import com.example.demo.model.response.AccountResponse;
import com.example.demo.model.response.LoginResponse;
import com.example.demo.reponsitory.AuthenticationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService implements UserDetailsService {

    @Autowired
    private final AuthenticationRepository authenticationRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private final TokenService tokenService;

    /**
     * ✅ GET CURRENT LOGGED IN ACCOUNT
     * Lấy thông tin account đang login từ SecurityContext
     */
    public Account getCurrentAccount() {
        // Lấy Authentication object từ SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationException("No authenticated user found");
        }

        // Lấy principal (Account object) từ authentication
        Object principal = authentication.getPrincipal();

        if (principal instanceof Account) {
            return (Account) principal;
        }

        // Fallback: nếu principal là string (email)
        if (principal instanceof String) {
            String email = (String) principal;
            return authenticationRepository.findByEmailAndIsDeletedFalse(email)
                    .orElseThrow(() -> new AuthenticationException("User not found"));
        }

        throw new AuthenticationException("Invalid authentication principal");
    }

    /**
     * ✅ GET CURRENT ACCOUNT ID
     */
    public Long getCurrentAccountId() {
        Account account = getCurrentAccount();
        return account.getId();
    }

    /**
     * ✅ CHECK IF CURRENT USER HAS ROLE
     */
    public boolean currentUserHasRole(String role) {
        try {
            Account account = getCurrentAccount();
            return role.equalsIgnoreCase(account.getRole());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * ✅ UserDetailsService implementation - cho Spring Security
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Account account = authenticationRepository.findByEmailAndIsDeletedFalse(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        return account;
    }

    /**
     * ✅ REGISTER
     */
    @Transactional
    public Map<String, String> register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        // Check email exists
        if (authenticationRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        // Check username exists
        if (authenticationRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username is already taken. Please choose a different username.");
        }

        // Create new account
        Account account = new Account();
        account.setUsername(request.getUsername());
        account.setEmail(request.getEmail());
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        account.setDeleted(false);
        account.setRole("user"); // Default role

        authenticationRepository.save(account);

        log.info("User registered successfully: {}", account.getUsername());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Registration successful! Please login with your credentials.");
        return response;
    }

    /**
     * ✅ LOGIN - Sử dụng TokenService có sẵn
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        // Find account by email
        Account account = authenticationRepository.findByEmailAndIsDeletedFalse(request.getEmail())
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), account.getPassword())) {
            throw new AuthenticationException("Invalid email or password");
        }

        // ✅ Generate token using existing TokenService
        String token = tokenService.generateToken(account);

        log.info("User logged in successfully: {}", account.getUsername());

        return LoginResponse.builder()
                .token(token)
                .id(account.getId())
                .username(account.getUsername())
                .email(account.getEmail())
                .role(account.getRole() != null ? account.getRole() : "user")
                .phone(account.getPhone())
                .card(account.getCccd())
                .driverLicense(account.getDriverLicense())
                .message("Login successful!")
                .build();
    }

    /**
     * ✅ GET ALL ACCOUNTS
     */
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        List<Account> accounts = authenticationRepository.findByIsDeletedFalse();

        return accounts.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * ✅ GET ACCOUNT BY ID
     */
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {
        Account account = authenticationRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        return convertToResponse(account);
    }

    /**
     * ✅ SEARCH BY USERNAME
     */
    @Transactional(readOnly = true)
    public List<AccountResponse> searchByUsername(String username) {
        List<Account> accounts = authenticationRepository.searchByUsername(username);

        return accounts.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * ✅ UPDATE ACCOUNT
     */
    @Transactional
    public AccountResponse updateAccount(Long id, UpdateAccountRequest request) {
        log.info("Updating account: {}", id);

        Account account = authenticationRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        // Check username uniqueness
        if (request.getUsername() != null && !request.getUsername().equals(account.getUsername())) {
            if (authenticationRepository.existsByUsername(request.getUsername())) {
                throw new DuplicateResourceException("Username is already taken by another user. Please choose a different username.");
            }
            account.setUsername(request.getUsername());
        }

        // Check email uniqueness
        if (request.getEmail() != null && !request.getEmail().equals(account.getEmail())) {
            if (authenticationRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Email already exists");
            }
            account.setEmail(request.getEmail());
        }

        // Update other fields
        if (request.getPhone() != null) {
            account.setPhone(request.getPhone());
        }

        if (request.getGender() != null) {
            // Lưu vào field mới (cần thêm vào Account entity)
        }

        if (request.getBirthDate() != null) {
            // Lưu vào field mới (cần thêm vào Account entity)
        }

        if (request.getCard() != null) {
            account.setCccd(request.getCard());
        }

        if (request.getDriverLicense() != null) {
            account.setDriverLicense(request.getDriverLicense());
        }

        Account updatedAccount = authenticationRepository.save(account);
        log.info("Account updated successfully");

        return convertToResponse(updatedAccount);
    }

    /**
     * ✅ UPDATE ROLE
     */
    @Transactional
    public AccountResponse updateAccountRole(Long id, String newRole) {
        log.info("Updating role for account: {} to {}", id, newRole);

        Account account = authenticationRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        account.setRole(newRole);

        Account updatedAccount = authenticationRepository.save(account);
        log.info("Role updated successfully");

        return convertToResponse(updatedAccount);
    }

    /**
     * ✅ DELETE ACCOUNT
     */
    @Transactional
    public void deleteAccount(Long id) {
        log.info("Deleting account: {}", id);

        Account account = authenticationRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        account.setDeleted(true);
        authenticationRepository.save(account);

        log.info("Account deleted successfully");
    }

    /**
     * ✅ Convert to Response
     */
    private AccountResponse convertToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .username(account.getRealUsername())
                .email(account.getEmail())
                .phone(account.getPhone())
                .role(account.getRole() != null ? account.getRole() : "user")
                .card(account.getCccd())
                .driverLicense(account.getDriverLicense())
                .build();
    }
}
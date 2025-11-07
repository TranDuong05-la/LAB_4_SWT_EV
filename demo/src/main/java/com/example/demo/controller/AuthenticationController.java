package com.example.demo.controller;
import com.example.demo.model.request.LoginRequest;
import com.example.demo.model.request.RegisterRequest;
import com.example.demo.model.request.UpdateAccountRequest;
import com.example.demo.model.response.AccountResponse;
import com.example.demo.model.response.LoginResponse;
import com.example.demo.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication APIs")
public class AuthenticationController {

    @Autowired
    private final AuthenticationService authenticationService;

    /**
     * ✅ REGISTER
     * POST /api/register
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new account")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        Map<String, String> response = authenticationService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * ✅ LOGIN
     * POST /api/login
     */
    @PostMapping("/login")
    @Operation(summary = "Login to account")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authenticationService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * ✅ LOGOUT
     * POST /api/logout
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout (client-side token removal)")
    public ResponseEntity<Map<String, String>> logout() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logout successful. Please remove token from client.");
        return ResponseEntity.ok(response);
    }

    /**
     * ✅ GET ALL ACCOUNTS
     * GET /api/accounts
     */
    @GetMapping("/accounts")
    @Operation(summary = "Get all accounts (Admin/Staff only)")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        List<AccountResponse> response = authenticationService.getAllAccounts();
        return ResponseEntity.ok(response);
    }

    /**
     * ✅ SEARCH BY USERNAME
     * GET /api/accounts/search?username={username}
     */
    @GetMapping("/accounts/search")
    @Operation(summary = "Search accounts by username")
    public ResponseEntity<List<AccountResponse>> searchByUsername(@RequestParam String username) {
        List<AccountResponse> response = authenticationService.searchByUsername(username);
        return ResponseEntity.ok(response);
    }

    /**
     * ✅ GET ACCOUNT BY ID
     * GET /api/accounts/{id}
     */
    @GetMapping("/accounts/{id}")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable Long id) {
        AccountResponse response = authenticationService.getAccountById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * ✅ UPDATE ACCOUNT
     * PUT /api/accounts/{id}
     */
    @PutMapping("/accounts/{id}")
    @Operation(summary = "Update account information")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAccountRequest request) {
        AccountResponse response = authenticationService.updateAccount(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * ✅ UPDATE ROLE
     * PUT /api/accounts/{id}/role
     */
    @PutMapping("/accounts/{id}/role")
    @Operation(summary = "Update account role (Admin only)")
    public ResponseEntity<AccountResponse> updateAccountRole(
            @PathVariable Long id,
            @RequestParam String role) {
        AccountResponse response = authenticationService.updateAccountRole(id, role);
        return ResponseEntity.ok(response);
    }

    /**
     * ✅ DELETE ACCOUNT
     * DELETE /api/accounts/{id}
     */
    @DeleteMapping("/accounts/{id}")
    @Operation(summary = "Delete account (soft delete)")
    public ResponseEntity<Map<String, String>> deleteAccount(@PathVariable Long id) {
        authenticationService.deleteAccount(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Account deleted successfully");
        response.put("accountId", id.toString());

        return ResponseEntity.ok(response);
    }
}
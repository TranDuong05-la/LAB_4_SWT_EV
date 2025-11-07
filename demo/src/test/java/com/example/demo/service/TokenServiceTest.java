package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.reponsitory.AuthenticationRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.SecretKey;
import java.lang.reflect.Field;
import java.util.Date;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TokenService Unit Tests")
class TokenServiceTest {

    @Mock
    private AuthenticationRepository authenticationRepository;

    @InjectMocks
    private TokenService tokenService;

    private Account testAccount;
    private final String SECRET_KEY = "Qk1qTndBR1ZxN2x2c0pZcE5PYmZqR3h5V2xkUnF1c1E=";

    @BeforeEach
    void setUp() {
        // Setup test account
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");
        testAccount.setPassword("encodedPassword");
        testAccount.setRole("USER");
    }

    // ==================== GENERATE TOKEN TESTS ====================

    @Test
    @DisplayName("Should generate token successfully for valid account")
    void testGenerateToken_Success() {
        // Act
        String token = tokenService.generateToken(testAccount);

        // Assert
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts: header.payload.signature
    }

    @Test
    @DisplayName("Should generate token with correct subject (account ID)")
    void testGenerateToken_CorrectSubject() {
        // Act
        String token = tokenService.generateToken(testAccount);

        // Assert
        Claims claims = tokenService.extractAllClaims(token);
        assertThat(claims.getSubject()).isEqualTo("1");
    }

    @Test
    @DisplayName("Should generate token with issue date")
    void testGenerateToken_HasIssueDate() {
        // Arrange
        long beforeGeneration = System.currentTimeMillis();

        // Act
        String token = tokenService.generateToken(testAccount);

        // Assert
        Claims claims = tokenService.extractAllClaims(token);
        Date issuedAt = claims.getIssuedAt();

        assertThat(issuedAt).isNotNull();
        long now = System.currentTimeMillis();
        long diff = Math.abs(now - issuedAt.getTime());
        assertThat(diff).isLessThan(5000); // Within 5 seconds
    }

    @Test
    @DisplayName("Should generate token with 7 days expiration")
    void testGenerateToken_HasExpirationDate() {
        // Act
        String token = tokenService.generateToken(testAccount);

        // Assert
        Claims claims = tokenService.extractAllClaims(token);
        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();

        assertThat(expiration).isNotNull();

        // Calculate difference in milliseconds
        long diff = expiration.getTime() - issuedAt.getTime();
        long sevenDaysInMillis = 7L * 24 * 60 * 60 * 1000; // 7 days

        assertThat(diff).isEqualTo(sevenDaysInMillis);
    }

    @Test
    @DisplayName("Should generate different tokens for different accounts")
    void testGenerateToken_DifferentAccountsDifferentTokens() {
        // Arrange
        Account account2 = new Account();
        account2.setId(2L);
        account2.setUsername("testuser2");
        account2.setEmail("test2@example.com");

        // Act
        String token1 = tokenService.generateToken(testAccount);
        String token2 = tokenService.generateToken(account2);

        // Assert
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    @DisplayName("Should generate different tokens at different times")
    void testGenerateToken_DifferentTimeDifferentTokens() throws InterruptedException {
        // Act
        String token1 = tokenService.generateToken(testAccount);
        Thread.sleep(1000); // Wait 1 second
        String token2 = tokenService.generateToken(testAccount);

        // Assert
        assertThat(token1).isNotEqualTo(token2); // Different issuedAt times
    }

    // ==================== EXTRACT TOKEN TESTS ====================

    @Test
    @DisplayName("Should extract account from valid token")
    void testExtractToken_Success() {
        // Arrange
        String token = tokenService.generateToken(testAccount);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);

        // Act
        Account result = tokenService.extractToken(token);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("test@example.com");
        assertThat(result.getEmail()).isEqualTo("test@example.com");

        verify(authenticationRepository).findAccountById(1L);
    }

    @Test
    @DisplayName("Should extract correct account ID from token")
    void testExtractToken_CorrectAccountId() {
        // Arrange
        Account account2 = new Account();
        account2.setId(123L);
        account2.setUsername("user123");

        String token = tokenService.generateToken(account2);
        when(authenticationRepository.findAccountById(123L)).thenReturn(account2);

        // Act
        Account result = tokenService.extractToken(token);

        // Assert
        assertThat(result.getId()).isEqualTo(123L);
        verify(authenticationRepository).findAccountById(123L);
    }

    @Test
    @DisplayName("Should return null when account not found in database")
    void testExtractToken_AccountNotFound() {
        // Arrange
        String token = tokenService.generateToken(testAccount);
        when(authenticationRepository.findAccountById(1L)).thenReturn(null);

        // Act
        Account result = tokenService.extractToken(token);

        // Assert
        assertThat(result).isNull();
        verify(authenticationRepository).findAccountById(1L);
    }

    // ==================== EXTRACT CLAIMS TESTS ====================

    @Test
    @DisplayName("Should extract all claims from token")
    void testExtractAllClaims_Success() {
        // Arrange
        String token = tokenService.generateToken(testAccount);

        // Act
        Claims claims = tokenService.extractAllClaims(token);

        // Assert
        assertThat(claims).isNotNull();
        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isNotNull();
    }

    @Test
    @DisplayName("Should extract specific claim using resolver function")
    void testExtractClaim_WithResolver() {
        // Arrange
        String token = tokenService.generateToken(testAccount);

        // Act
        String subject = tokenService.extractClaim(token, Claims::getSubject);
        Date issuedAt = tokenService.extractClaim(token, Claims::getIssuedAt);
        Date expiration = tokenService.extractClaim(token, Claims::getExpiration);

        // Assert
        assertThat(subject).isEqualTo("1");
        assertThat(issuedAt).isNotNull();
        assertThat(expiration).isNotNull();
    }

    @Test
    @DisplayName("Should extract subject claim correctly")
    void testExtractClaim_Subject() {
        // Arrange
        String token = tokenService.generateToken(testAccount);

        // Act
        String subject = tokenService.extractClaim(token, Claims::getSubject);

        // Assert
        assertThat(subject).isEqualTo("1");
    }

    @Test
    @DisplayName("Should extract expiration claim correctly")
    void testExtractClaim_Expiration() {
        // Arrange
        String token = tokenService.generateToken(testAccount);

        // Act
        Date expiration = tokenService.extractClaim(token, Claims::getExpiration);

        // Assert
        assertThat(expiration).isNotNull();
        assertThat(expiration.getTime()).isGreaterThan(System.currentTimeMillis());
    }

    // ==================== SIGN-IN KEY TESTS ====================

    @Test
    @DisplayName("Should get signing key successfully")
    void testGetSignInKey_Success() {
        // Act
        SecretKey key = tokenService.getSignInKey();

        // Assert
        assertThat(key).isNotNull();
        assertThat(key.getAlgorithm()).isEqualTo("HmacSHA256");
    }

    @Test
    @DisplayName("Should generate same signing key on multiple calls")
    void testGetSignInKey_ConsistentKey() {
        // Act
        SecretKey key1 = tokenService.getSignInKey();
        SecretKey key2 = tokenService.getSignInKey();

        // Assert
        assertThat(key1.getEncoded()).isEqualTo(key2.getEncoded());
    }

    // ==================== EDGE CASES & VALIDATION ====================

    @Test
    @DisplayName("Should throw exception for invalid token format")
    void testExtractAllClaims_InvalidToken() {
        // Arrange
        String invalidToken = "invalid.token.format";

        // Act & Assert
        assertThatThrownBy(() -> tokenService.extractAllClaims(invalidToken))
                .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should throw exception for tampered token")
    void testExtractAllClaims_TamperedToken() {
        // Arrange
        String token = tokenService.generateToken(testAccount);
        String tamperedToken = token.substring(0, token.length() - 5) + "XXXXX";

        // Act & Assert
        assertThatThrownBy(() -> tokenService.extractAllClaims(tamperedToken))
                .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should throw exception for expired token")
    void testExtractAllClaims_ExpiredToken() throws Exception {
        // Arrange - Create expired token manually
        SecretKey key = tokenService.getSignInKey();
        String expiredToken = Jwts.builder()
                .subject(testAccount.getId() + "")
                .issuedAt(new Date(System.currentTimeMillis() - 1000 * 60 * 60 * 24 * 8)) // 8 days ago
                .expiration(new Date(System.currentTimeMillis() - 1000)) // Expired 1 second ago
                .signWith(key)
                .compact();

        // Act & Assert
        assertThatThrownBy(() -> tokenService.extractAllClaims(expiredToken))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    @DisplayName("Should handle account with large ID")
    void testGenerateToken_LargeAccountId() {
        // Arrange
        Account accountWithLargeId = new Account();
        accountWithLargeId.setId(999999999L);
        accountWithLargeId.setUsername("largeIdUser");

        // Act
        String token = tokenService.generateToken(accountWithLargeId);

        // Assert
        Claims claims = tokenService.extractAllClaims(token);
        assertThat(claims.getSubject()).isEqualTo("999999999");
    }

    @Test
    @DisplayName("Should generate token for account with minimal data")
    void testGenerateToken_MinimalAccount() {
        // Arrange
        Account minimalAccount = new Account();
        minimalAccount.setId(42L);

        // Act
        String token = tokenService.generateToken(minimalAccount);

        // Assert
        assertThat(token).isNotNull();
        Claims claims = tokenService.extractAllClaims(token);
        assertThat(claims.getSubject()).isEqualTo("42");
    }

    @Test
    @DisplayName("Should verify token signature correctly")
    void testTokenSignature_Valid() {
        // Arrange
        String token = tokenService.generateToken(testAccount);

        // Act & Assert - Should not throw exception
        assertThatCode(() -> tokenService.extractAllClaims(token))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should reject token signed with different key")
    void testTokenSignature_DifferentKey() {
        // Arrange - Create token with different key
        SecretKey differentKey = Keys.hmacShaKeyFor(
                "RGlmZmVyZW50U2VjcmV0S2V5Rm9yVGVzdGluZ1B1cnBvc2VzMTIzNDU2".getBytes()
        );

        String tokenWithDifferentKey = Jwts.builder()
                .subject(testAccount.getId() + "")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24 * 7))
                .signWith(differentKey)
                .compact();

        // Act & Assert
        assertThatThrownBy(() -> tokenService.extractAllClaims(tokenWithDifferentKey))
                .isInstanceOf(Exception.class);
    }
}
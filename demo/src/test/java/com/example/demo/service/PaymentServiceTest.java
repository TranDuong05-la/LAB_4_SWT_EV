package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Bike;
import com.example.demo.entity.Bill;
import com.example.demo.model.request.BillRequest;
import com.example.demo.reponsitory.AuthenticationRepository;
import com.example.demo.reponsitory.BillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService Unit Tests - VNPay Integration")
class PaymentServiceTest {

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private BillRepository billRepository;

    @Mock
    private AuthenticationRepository accountRepository;

    @Mock
    private BillService billService;  // THÊM DÒng NÀY

    @InjectMocks
    private PaymentService paymentService;

    private BillRequest billRequest;
    private Bill testBill;
    private Bike testBike;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        // Setup test account
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");

        // Setup test bike
        testBike = new Bike();
        testBike.setId(1L);
        testBike.setLicenseState("29A-12345");
        testBike.setBrand("Tesla");

        // Setup test bill
        testBill = new Bill();
        testBill.setId(1L);
        testBill.setVehicle(testBike);
        testBill.setType("MAINTENANCE");
        testBill.setPrice(new BigDecimal("1000"));
        testBill.setStatus("PENDING");
        testBill.setCreatedAt(LocalDateTime.now());
        testBill.setAccount(testAccount);
        testBill.setDeleted(false);

        // Setup BillRequest
        billRequest = new BillRequest();
        billRequest.setUserId(1L);
        billRequest.setVehicleId(1L);
        billRequest.setType("MAINTENANCE");
        billRequest.setPrice(new BigDecimal("1000"));
        billRequest.setStatus("PENDING");
    }

    // ==================== CREATE PAYMENT URL TESTS ====================

    @Test
    @DisplayName("Should create VNPay payment URL successfully with valid bill")
    void testCreatePaymentUrl_Success() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).isNotNull();
        assertThat(paymentUrl).isNotEmpty();
        assertThat(paymentUrl).startsWith("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?");

        assertThat(paymentUrl).contains("vnp_Version=2.1.0");
        assertThat(paymentUrl).contains("vnp_Command=pay");
        assertThat(paymentUrl).contains("vnp_TmnCode=I0LPAFY5");
        assertThat(paymentUrl).contains("vnp_Amount=100000");
        assertThat(paymentUrl).contains("vnp_SecureHash=");

        verify(billService).createBill(billRequest);
    }

    @Test
    @DisplayName("Should create payment URL with correct amount format (multiply by 100)")
    void testCreatePaymentUrl_AmountFormat() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        testBill.setPrice(new BigDecimal("5000"));
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).contains("vnp_Amount=500000");
    }

    @Test
    @DisplayName("Should create payment URL with correct return URL containing bill ID")
    void testCreatePaymentUrl_ReturnUrlWithBillId() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        testBill.setId(123L);
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).contains("vnp_ReturnUrl=http%3A%2F%2Flocalhost%3A8080%2Fapi%2Fpayments%2Fsuccess%2F123");
        assertThat(paymentUrl).contains("vnp_OrderInfo=Thanh+toan+cho+ma+GD%3A+123");
    }

    @Test
    @DisplayName("Should include unique transaction reference (vnp_TxnRef)")
    void testCreatePaymentUrl_UniqueTxnRef() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl1 = paymentService.createPaymentUrl(billRequest);
        String paymentUrl2 = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl1).contains("vnp_TxnRef=");
        assertThat(paymentUrl2).contains("vnp_TxnRef=");

        String txnRef1 = extractParamFromUrl(paymentUrl1, "vnp_TxnRef");
        String txnRef2 = extractParamFromUrl(paymentUrl2, "vnp_TxnRef");

        assertThat(txnRef1).isNotEqualTo(txnRef2);
        assertThat(txnRef1).hasSize(6);
        assertThat(txnRef2).hasSize(6);
    }

    @Test
    @DisplayName("Should include current timestamp in vnp_CreateDate")
    void testCreatePaymentUrl_IncludesCreateDate() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).contains("vnp_CreateDate=");

        String createDate = extractParamFromUrl(paymentUrl, "vnp_CreateDate");
        assertThat(createDate).matches("\\d{14}");
    }

    @Test
    @DisplayName("Should generate valid HMAC-SHA512 signature")
    void testCreatePaymentUrl_ValidSignature() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).contains("vnp_SecureHash=");

        String secureHash = extractParamFromUrl(paymentUrl, "vnp_SecureHash");
        assertThat(secureHash).isNotNull();
        assertThat(secureHash).hasSize(128);
        assertThat(secureHash).matches("[a-f0-9]{128}");
    }

    @Test
    @DisplayName("Should URL encode all parameters correctly")
    void testCreatePaymentUrl_UrlEncoding() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).contains("%3A");
        assertThat(paymentUrl).contains("%2F");
        assertThat(paymentUrl).contains("+");
    }

    @Test
    @DisplayName("Should create payment URL with large amount")
    void testCreatePaymentUrl_LargeAmount() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        testBill.setPrice(new BigDecimal("999999"));
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).contains("vnp_Amount=99999900");
    }

    @Test
    @DisplayName("Should create payment URL with minimum amount")
    void testCreatePaymentUrl_MinimumAmount() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        testBill.setPrice(new BigDecimal("1"));
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);  // ✅ Mock billService

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).contains("vnp_Amount=100");
    }

    @Test
    @DisplayName("Should use correct VNPay sandbox URL")
    void testCreatePaymentUrl_CorrectBaseUrl() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(paymentUrl).startsWith("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html");
    }

    @Test
    @DisplayName("Should include all required VNPay parameters")
    void testCreatePaymentUrl_AllRequiredParameters() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // Assert
        String[] requiredParams = {
                "vnp_Version",
                "vnp_Command",
                "vnp_TmnCode",
                "vnp_Locale",
                "vnp_CurrCode",
                "vnp_TxnRef",
                "vnp_OrderInfo",
                "vnp_OrderType",
                "vnp_Amount",
                "vnp_ReturnUrl",
                "vnp_CreateDate",
                "vnp_IpAddr",
                "vnp_SecureHash"
        };

        for (String param : requiredParams) {
            assertThat(paymentUrl).contains(param + "=");
        }
    }

    @Test
    @DisplayName("Should throw exception when bill service fails")
    void testCreatePaymentUrl_BillServiceFails() {
        // Arrange
        when(billService.createBill(any(BillRequest.class)))
                .thenThrow(new RuntimeException("Failed to create bill"));

        // Act & Assert
        assertThatThrownBy(() -> paymentService.createPaymentUrl(billRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to create bill");
    }

    @Test
    @DisplayName("Should handle concurrent payment URL creation")
    void testCreatePaymentUrl_ConcurrentCalls() throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        // Arrange
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        // Act
        String url1 = paymentService.createPaymentUrl(billRequest);
        String url2 = paymentService.createPaymentUrl(billRequest);
        String url3 = paymentService.createPaymentUrl(billRequest);

        // Assert
        assertThat(url1).isNotEqualTo(url2);
        assertThat(url2).isNotEqualTo(url3);
        assertThat(url1).isNotEqualTo(url3);

        assertThat(url1).contains("vnp_SecureHash=");
        assertThat(url2).contains("vnp_SecureHash=");
        assertThat(url3).contains("vnp_SecureHash=");

        verify(billService, times(3)).createBill(billRequest);
    }

    // ==================== HELPER METHODS ====================

    private String extractParamFromUrl(String url, String paramName) {
        String[] parts = url.split("\\?")[1].split("&");
        for (String part : parts) {
            String[] keyValue = part.split("=");
            if (keyValue[0].equals(paramName)) {
                return keyValue.length > 1 ? keyValue[1] : "";
            }
        }
        return null;
    }
}
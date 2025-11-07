package com.example.demo.service;

import com.example.demo.entity.*;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService - Main Flow Tests")
class PaymentServiceTest {

    @Mock private ModelMapper modelMapper;
    @Mock private BillRepository billRepository;
    @Mock private AuthenticationRepository accountRepository;
    @Mock private BillService billService;

    @InjectMocks
    private PaymentService paymentService;

    private BillRequest billRequest;
    private Bill testBill;

    @BeforeEach
    void setUp() {
        Account testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");

        Bike testBike = new Bike();
        testBike.setId(1L);
        testBike.setLicenseState("29A-12345");

        testBill = new Bill();
        testBill.setId(1L);
        testBill.setVehicle(testBike);
        testBill.setType("MAINTENANCE");
        testBill.setPrice(new BigDecimal("1000"));
        testBill.setStatus("PENDING");
        testBill.setCreatedAt(LocalDateTime.now());
        testBill.setAccount(testAccount);
        testBill.setDeleted(false);

        billRequest = new BillRequest();
        billRequest.setUserId(1L);
        billRequest.setVehicleId(1L);
        billRequest.setType("MAINTENANCE");
        billRequest.setPrice(new BigDecimal("1000"));
        billRequest.setStatus("PENDING");
    }

    // ==================== ❌ EXPECTED vs ACTUAL (RÕ RÀNG) ====================

    @Test
    @DisplayName("Payment amount format validation")
    void testPaymentAmount() throws Exception {
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String paymentUrl = paymentService.createPaymentUrl(billRequest);
        String actualAmount = extractParamFromUrl(paymentUrl, "vnp_Amount");

        // ✅ SỬ DỤNG assertEquals ĐỂ ERROR MESSAGE RÕ RÀNG
        String expectedAmount = "200000";
        assertEquals(expectedAmount, actualAmount, "Payment amount mismatch");

        // ERROR OUTPUT SẼ LÀ:
        // Expected :200000
        // Actual   :100000
    }

    @Test
    @DisplayName("Payment command validation")
    void testPaymentCommand() throws Exception {
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String paymentUrl = paymentService.createPaymentUrl(billRequest);
        String actualCommand = extractParamFromUrl(paymentUrl, "vnp_Command");

        // ✅ ERROR MESSAGE RÕ RÀNG HƠN
        String expectedCommand = "transfer";
        assertEquals(expectedCommand, actualCommand,
                String.format("Payment command mismatch. Full URL: %s",
                        paymentUrl.substring(0, Math.min(200, paymentUrl.length()))));

        // ERROR OUTPUT SẼ LÀ:
        // Expected :transfer
        // Actual   :pay
        // Payment command mismatch. Full URL: https://sandbox.vnpayment.vn/...
    }

    @Test
    @DisplayName("Payment version validation")
    void testPaymentVersion() throws Exception {
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String paymentUrl = paymentService.createPaymentUrl(billRequest);
        String actualVersion = extractParamFromUrl(paymentUrl, "vnp_Version");

        // ✅ THÊM CONTEXT VÀO ERROR MESSAGE
        assertEquals("3.0.0", actualVersion,
                () -> String.format("VNPay version mismatch. Expected 3.0.0 but API returned: %s", actualVersion));

        // ERROR OUTPUT:
        // Expected :3.0.0
        // Actual   :2.1.0
        // VNPay version mismatch. Expected 3.0.0 but API returned: 2.1.0
    }

    // ==================== ✅ PASSING TESTS ====================

    @Test
    @DisplayName("Create VNPay payment URL successfully")
    void testCreatePaymentUrl_Success() throws Exception {
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        assertThat(paymentUrl).isNotNull();
        assertThat(paymentUrl).startsWith("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?");

        // ✅ VERIFY TỪNG PARAM
        assertEquals("2.1.0", extractParamFromUrl(paymentUrl, "vnp_Version"));
        assertEquals("pay", extractParamFromUrl(paymentUrl, "vnp_Command"));
        assertEquals("100000", extractParamFromUrl(paymentUrl, "vnp_Amount"));
        assertEquals("I0LPAFY5", extractParamFromUrl(paymentUrl, "vnp_TmnCode"));
    }

    @Test
    @DisplayName("Payment URL contains correct return URL")
    void testCreatePaymentUrl_ReturnUrl() throws Exception {
        testBill.setId(123L);
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String paymentUrl = paymentService.createPaymentUrl(billRequest);
        String returnUrl = extractParamFromUrl(paymentUrl, "vnp_ReturnUrl");

        // ✅ DECODE URL ĐỂ SO SÁNH DỄ HƠNG
        String decodedReturnUrl = java.net.URLDecoder.decode(returnUrl, "UTF-8");
        String expectedReturnUrl = "http://localhost:8080/api/payments/success/123";

        assertEquals(expectedReturnUrl, decodedReturnUrl, "Return URL mismatch");
    }

    @Test
    @DisplayName("Payment URL includes unique transaction reference")
    void testCreatePaymentUrl_UniqueTxnRef() throws Exception {
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String url1 = paymentService.createPaymentUrl(billRequest);
        String url2 = paymentService.createPaymentUrl(billRequest);

        String txnRef1 = extractParamFromUrl(url1, "vnp_TxnRef");
        String txnRef2 = extractParamFromUrl(url2, "vnp_TxnRef");

        assertThat(txnRef1).isNotEqualTo(txnRef2);
        assertThat(txnRef1).hasSize(6);
        assertThat(txnRef2).hasSize(6);
    }

    @Test
    @DisplayName("Payment URL includes valid HMAC-SHA512 signature")
    void testCreatePaymentUrl_ValidSignature() throws Exception {
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String paymentUrl = paymentService.createPaymentUrl(billRequest);
        String secureHash = extractParamFromUrl(paymentUrl, "vnp_SecureHash");

        assertThat(secureHash).isNotNull();
        assertEquals(128, secureHash.length(), "Signature length should be 128 characters (SHA-512)");
        assertTrue(secureHash.matches("[a-f0-9]{128}"), "Signature should be hex format");
    }

    @Test
    @DisplayName("Payment URL with large amount")
    void testCreatePaymentUrl_LargeAmount() throws Exception {
        testBill.setPrice(new BigDecimal("999999"));
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String paymentUrl = paymentService.createPaymentUrl(billRequest);
        String amount = extractParamFromUrl(paymentUrl, "vnp_Amount");

        assertEquals("99999900", amount, "Large amount should be multiplied by 100");
    }

    @Test
    @DisplayName("Reject payment when bill service fails")
    void testCreatePaymentUrl_BillServiceFails() {
        when(billService.createBill(any(BillRequest.class)))
                .thenThrow(new RuntimeException("Failed to create bill"));

        assertThatThrownBy(() -> paymentService.createPaymentUrl(billRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to create bill");
    }

    @Test
    @DisplayName("Verify all required VNPay parameters exist")
    void testCreatePaymentUrl_AllRequiredParams() throws Exception {
        when(billService.createBill(any(BillRequest.class))).thenReturn(testBill);

        String paymentUrl = paymentService.createPaymentUrl(billRequest);

        // ✅ VERIFY TẤT CẢ PARAMS BẮT BUỘC
        String[] requiredParams = {
                "vnp_Version", "vnp_Command", "vnp_TmnCode", "vnp_Locale",
                "vnp_CurrCode", "vnp_TxnRef", "vnp_OrderInfo", "vnp_OrderType",
                "vnp_Amount", "vnp_ReturnUrl", "vnp_CreateDate", "vnp_IpAddr", "vnp_SecureHash"
        };

        for (String param : requiredParams) {
            String value = extractParamFromUrl(paymentUrl, param);
            assertThat(value)
                    .withFailMessage("Missing required parameter: %s", param)
                    .isNotNull()
                    .isNotEmpty();
        }
    }

    // ==================== HELPER ====================

    /**
     * Extract parameter value from URL query string
     */
    private String extractParamFromUrl(String url, String paramName) {
        if (!url.contains("?")) return null;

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
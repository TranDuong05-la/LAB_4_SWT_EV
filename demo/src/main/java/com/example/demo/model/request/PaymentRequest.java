package com.example.demo.model.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {

    @NotNull(message = "User ID cannot be null")
    private Long userId;

    @NotNull(message = "Bill ID cannot be null")
    private Long billId;

    @NotNull(message = "Amount cannot be null")
    @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Amount can have at most 10 integer digits and 2 fraction digits")
    private BigDecimal amount;

    @NotBlank(message = "Payment type cannot be empty")
    @Size(max = 50, message = "Payment type cannot exceed 50 characters")
    @Pattern(regexp = "CREDIT_CARD|PAYPAL|CASH|BANK_TRANSFER", message = "Payment type must be CREDIT_CARD, PAYPAL, CASH, or BANK_TRANSFER")
    private String type;


    @Size(max = 50, message = "Status cannot exceed 50 characters")
    @Pattern(regexp = "PENDING|COMPLETED|FAILED|REFUNDED", message = "Status must be PENDING, COMPLETED, FAILED, or REFUNDED")
    private String status;
}
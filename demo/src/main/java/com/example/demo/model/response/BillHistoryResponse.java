package com.example.demo.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BillHistoryResponse {
    private Long billId;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
}

package com.example.demo.controller;

import com.example.demo.entity.Account;
import com.example.demo.entity.Bill;
import com.example.demo.model.request.BillRequest;
import com.example.demo.reponsitory.BillRepository;
import com.example.demo.service.AuthenticationService;
import com.example.demo.service.PaymentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    @Autowired
    BillRepository billRepository;
    @Autowired
    AuthenticationService authenticationService;

    @PostMapping
    public ResponseEntity createPaymentURL(@RequestBody BillRequest billRequest) throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        String paymentURL = paymentService.createPaymentUrl(billRequest);
        return new ResponseEntity<>(paymentURL, HttpStatus.OK);
    }


    @GetMapping("/success/{billId}")
    public ResponseEntity<Void> updateStatus(@PathVariable long billId,
                                             @RequestParam Map<String, String> params,
                                             HttpServletResponse response) throws IOException {

        String vnpResponseCode = params.get("vnp_ResponseCode"); // ✅ đúng tên tham số

        boolean isSuccess = "00".equals(vnpResponseCode);
        String redirectUrl = "https://chatgpt.com";

        if (isSuccess) {
            Bill bill = billRepository.findById(billId)
                    .orElseThrow(() -> new RuntimeException("Bill not found"));
            bill.setStatus("PAID");

            billRepository.save(bill);

        }

        response.sendRedirect(redirectUrl);
        return ResponseEntity.ok().build();
    }


}
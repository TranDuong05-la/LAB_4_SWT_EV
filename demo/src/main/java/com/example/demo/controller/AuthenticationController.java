package com.example.demo.controller;

import com.example.demo.entity.Account;
import com.example.demo.model.request.LoginRequest;
import com.example.demo.model.response.AccountResponse;
import com.example.demo.service.AuthenticationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@SecurityRequirement(name = "api")
public class AuthenticationController {
    // S.O.L.I.D

    // điều hướng(Contoller) => xử lí logic(service) => lưu DB(reponsitory)(JPA)

    @Autowired
    AuthenticationService authenticationService;
    //

    // register
    @PostMapping("/api/register")
    public ResponseEntity register(@Valid @RequestBody Account account) {
        // nhận yêu cầu từ FE
        // => đẩy qua AuthenticationService

        Account NewAccount =  authenticationService.register(account);// nhan request
        return ResponseEntity.ok(NewAccount);
    }

    @PostMapping("/api/login")
    public ResponseEntity login(@Valid @RequestBody LoginRequest loginRequest) {
        AccountResponse account = authenticationService.login(loginRequest);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/api/account")
    public ResponseEntity getAllAccount(){
        List<Account> accounts = authenticationService.getAllAccount();
        return ResponseEntity.ok(accounts);

    }

    @GetMapping("/api/account/current")
    public ResponseEntity getCurrentAccount(){
        return ResponseEntity.ok(authenticationService.getCurreentAccount());

    }


}

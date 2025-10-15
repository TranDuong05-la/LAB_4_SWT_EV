package com.example.demo.model.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data // tự tạo getter, setter
public class LoginRequest {
    @NotEmpty
    String email;
    @NotEmpty
    String password;
}

package com.example.demo.model.response;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
// gộp tất cả thuộc tính của acc
public class AccountResponse {
    long id;
    String fullName;
    String email;
    String gender;
    String phone;
    String token;

}

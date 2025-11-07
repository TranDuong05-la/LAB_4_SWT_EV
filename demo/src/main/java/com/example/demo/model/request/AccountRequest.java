package com.example.demo.model.request;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
public class AccountRequest {
    // For updates, fields might be optional unless required for specific operations
    // Using @Size(min=1) or @NotBlank for fields that *can* be updated but shouldn't be empty

    @Size(min = 1, max = 255, message = "Username cannot be empty and must be less than 255 characters")
    private String username;

    @Pattern(regexp = "^(0|\\+84)(\\s|\\.)?((3[2-9])|(5[689])|(7[06-9])|(8[1-689])|(9[0-46-9]))(\\d)(\\s|\\.)?(\\d{3})(\\s|\\.)?(\\d{3})$",
            message = "Phone number is invalid. Please use a valid Vietnamese phone number format.")
    private String phone;

    @Email(message = "Email should be valid")
    // Email update might require verification in a real system
    private String email;

    private String driverLicense;
    private String cccd;
    // Role update is usually restricted to ADMINs
    private String role;
}
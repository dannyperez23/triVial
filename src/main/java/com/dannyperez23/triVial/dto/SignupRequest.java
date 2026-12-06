package com.dannyperez23.triVial.dto;

import com.dannyperez23.triVial.validation.MaxBytes;
import jakarta.validation.constraints.*;

public record SignupRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 20, message = "Username must be 3-20 characters")
        @Pattern(regexp = "^[A-Za-z0-9_]+$",
                message = "Username can only contain letters, numbers, and underscores")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        @Size(max = 254, message = "Email must be 254 characters or fewer")
        String email,

        // BCrypt rejects passwords over 72 bytes.
        // 'MaxBytes' annotation validates size of password, 'Size' annotation validates character length
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64, message = "Password must be 8-64 characters")
        @MaxBytes(value = 72, message = "Password is too long")
        String password
) {
}

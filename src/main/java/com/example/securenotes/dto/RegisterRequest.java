package com.example.securenotes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body of POST /api/auth/register. Unknown fields (e.g. "role") are ignored. */
public record RegisterRequest(
        @NotBlank(message = "username is required")
        @Size(min = 3, max = 50, message = "username must be 3 to 50 characters")
        @Pattern(regexp = "^[A-Za-z0-9._-]+$",
                message = "username may contain only letters, digits, '.', '_' or '-'")
        String username,

        @NotBlank(message = "password is required")
        @Size(min = 8, max = 100, message = "password must be 8 to 100 characters")
        String password) {
}

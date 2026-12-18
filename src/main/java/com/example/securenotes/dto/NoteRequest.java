package com.example.securenotes.dto;

import com.example.securenotes.model.SecurityLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body for creating or updating a note. The owner is never taken from the
 * request; it is always the logged-in user.
 */
public record NoteRequest(
        @NotBlank @Size(max = 100) String title,
        @Size(max = 2000) String content,
        @NotNull SecurityLevel securityLevel) {
}

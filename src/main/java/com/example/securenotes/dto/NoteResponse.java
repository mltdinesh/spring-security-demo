package com.example.securenotes.dto;

import com.example.securenotes.model.SecureNote;
import com.example.securenotes.model.SecurityLevel;

import java.time.LocalDateTime;

public record NoteResponse(
        Long id,
        String title,
        String content,
        SecurityLevel securityLevel,
        String owner,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    /** Must be called inside a transaction: it touches the lazy owner. */
    public static NoteResponse from(SecureNote note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getSecurityLevel(),
                note.getOwner().getUsername(),
                note.getCreatedAt(),
                note.getUpdatedAt());
    }
}

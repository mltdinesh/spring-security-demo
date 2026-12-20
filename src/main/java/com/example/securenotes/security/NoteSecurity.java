package com.example.securenotes.security;

import com.example.securenotes.model.SecureNote;
import com.example.securenotes.model.SecurityLevel;
import com.example.securenotes.repository.SecureNoteRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Access rules used by @PreAuthorize expressions, e.g.
 * {@code @PreAuthorize("@noteSecurity.canRead(#id, authentication)")}.
 * A missing note is allowed through so the service can answer 404 instead of 403.
 */
@Component("noteSecurity")
@Transactional(readOnly = true)
public class NoteSecurity {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final SecureNoteRepository noteRepository;

    public NoteSecurity(SecureNoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    /** PUBLIC notes, the owner, or ADMIN. */
    public boolean canRead(Long noteId, Authentication auth) {
        Optional<SecureNote> note = noteRepository.findById(noteId);
        if (note.isEmpty()) {
            return true;
        }
        return note.get().getSecurityLevel() == SecurityLevel.PUBLIC
                || isOwner(note.get(), auth)
                || isAdmin(auth);
    }

    /** The owner or ADMIN. */
    public boolean canModify(Long noteId, Authentication auth) {
        Optional<SecureNote> note = noteRepository.findById(noteId);
        if (note.isEmpty()) {
            return true;
        }
        return isOwner(note.get(), auth) || isAdmin(auth);
    }

    private static boolean isOwner(SecureNote note, Authentication auth) {
        return auth != null && note.getOwner().getUsername().equals(auth.getName());
    }

    private static boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(authority -> ROLE_ADMIN.equals(authority.getAuthority()));
    }
}

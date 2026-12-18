package com.example.securenotes.service;

import com.example.securenotes.dto.NoteRequest;
import com.example.securenotes.dto.NoteResponse;
import com.example.securenotes.exception.NoteNotFoundException;
import com.example.securenotes.model.SecureNote;
import com.example.securenotes.model.SecurityLevel;
import com.example.securenotes.model.User;
import com.example.securenotes.repository.SecureNoteRepository;
import com.example.securenotes.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Note access rules:
 * - read:   PUBLIC notes for any logged-in user; PRIVATE notes for the owner or ADMIN
 * - update: owner only
 * - delete: owner or ADMIN
 * Denied access throws AccessDeniedException (mapped to 403).
 */
@Service
@Transactional(readOnly = true)
public class NoteService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final SecureNoteRepository noteRepository;
    private final UserRepository userRepository;

    public NoteService(SecureNoteRepository noteRepository, UserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    public List<NoteResponse> findPublicNotes() {
        return noteRepository.findBySecurityLevel(SecurityLevel.PUBLIC).stream()
                .map(NoteResponse::from)
                .toList();
    }

    public List<NoteResponse> findMyNotes(UserDetails currentUser) {
        return noteRepository.findByOwnerUsername(currentUser.getUsername()).stream()
                .map(NoteResponse::from)
                .toList();
    }

    public List<NoteResponse> findAllNotes() {
        return noteRepository.findAll().stream()
                .map(NoteResponse::from)
                .toList();
    }

    public NoteResponse findNote(Long id, UserDetails currentUser) {
        SecureNote note = getNote(id);
        if (note.getSecurityLevel() == SecurityLevel.PRIVATE
                && !isOwner(note, currentUser) && !isAdmin(currentUser)) {
            throw new AccessDeniedException("You are not allowed to read this note");
        }
        return NoteResponse.from(note);
    }

    @Transactional
    public NoteResponse createNote(NoteRequest request, UserDetails currentUser) {
        User owner = userRepository.findByUsername(currentUser.getUsername())
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user not in database: " + currentUser.getUsername()));
        SecureNote note = new SecureNote(request.title(), request.content(), request.securityLevel(), owner);
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional
    public NoteResponse updateNote(Long id, NoteRequest request, UserDetails currentUser) {
        SecureNote note = getNote(id);
        if (!isOwner(note, currentUser)) {
            throw new AccessDeniedException("Only the owner can update this note");
        }
        note.setTitle(request.title());
        note.setContent(request.content());
        note.setSecurityLevel(request.securityLevel());
        // flush so @PreUpdate sets updatedAt before we build the response
        return NoteResponse.from(noteRepository.saveAndFlush(note));
    }

    @Transactional
    public void deleteNote(Long id, UserDetails currentUser) {
        SecureNote note = getNote(id);
        if (!isOwner(note, currentUser) && !isAdmin(currentUser)) {
            throw new AccessDeniedException("Only the owner or an admin can delete this note");
        }
        noteRepository.delete(note);
    }

    private SecureNote getNote(Long id) {
        return noteRepository.findById(id).orElseThrow(() -> new NoteNotFoundException(id));
    }

    private static boolean isOwner(SecureNote note, UserDetails user) {
        return note.getOwner().getUsername().equals(user.getUsername());
    }

    private static boolean isAdmin(UserDetails user) {
        return user.getAuthorities().stream()
                .anyMatch(authority -> ROLE_ADMIN.equals(authority.getAuthority()));
    }
}

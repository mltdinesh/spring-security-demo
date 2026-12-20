package com.example.securenotes.service;

import com.example.securenotes.dto.NoteRequest;
import com.example.securenotes.dto.NoteResponse;
import com.example.securenotes.exception.NoteNotFoundException;
import com.example.securenotes.model.SecureNote;
import com.example.securenotes.model.SecurityLevel;
import com.example.securenotes.model.User;
import com.example.securenotes.repository.SecureNoteRepository;
import com.example.securenotes.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Note business logic. Access rules (read: PUBLIC, owner or ADMIN; update/delete:
 * owner or ADMIN) are enforced before these methods run, by @PreAuthorize on
 * NoteController using NoteSecurity.
 */
@Service
@Transactional(readOnly = true)
public class NoteService {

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

    public NoteResponse findNote(Long id) {
        return NoteResponse.from(getNote(id));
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
    public NoteResponse updateNote(Long id, NoteRequest request) {
        SecureNote note = getNote(id);
        note.setTitle(request.title());
        note.setContent(request.content());
        note.setSecurityLevel(request.securityLevel());
        // flush so @PreUpdate sets updatedAt before we build the response
        return NoteResponse.from(noteRepository.saveAndFlush(note));
    }

    @Transactional
    public void deleteNote(Long id) {
        noteRepository.delete(getNote(id));
    }

    private SecureNote getNote(Long id) {
        return noteRepository.findById(id).orElseThrow(() -> new NoteNotFoundException(id));
    }
}

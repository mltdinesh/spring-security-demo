package com.example.securenotes.controller;

import com.example.securenotes.dto.NoteRequest;
import com.example.securenotes.dto.NoteResponse;
import com.example.securenotes.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/public/all")
    public List<NoteResponse> publicNotes() {
        return noteService.findPublicNotes();
    }

    @GetMapping("/my-notes")
    public List<NoteResponse> myNotes(@AuthenticationPrincipal UserDetails currentUser) {
        return noteService.findMyNotes(currentUser);
    }

    // second layer on top of the /api/notes/admin/** URL rule in SecurityConfig
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<NoteResponse> allNotes() {
        return noteService.findAllNotes();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@noteSecurity.canRead(#id, authentication)")
    public NoteResponse getNote(@PathVariable Long id) {
        return noteService.findNote(id);
    }

    @PostMapping
    public ResponseEntity<NoteResponse> createNote(@Valid @RequestBody NoteRequest request,
                                                   @AuthenticationPrincipal UserDetails currentUser) {
        NoteResponse created = noteService.createNote(request, currentUser);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@noteSecurity.canModify(#id, authentication)")
    public NoteResponse updateNote(@PathVariable Long id, @Valid @RequestBody NoteRequest request) {
        return noteService.updateNote(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@noteSecurity.canModify(#id, authentication)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
    }
}

package com.example.securenotes.controller;

import com.example.securenotes.dto.NoteResponse;
import com.example.securenotes.service.NoteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** ADMIN-only endpoints; access is enforced in SecurityConfig for /api/admin/**. */
@RestController
@RequestMapping("/api/admin/notes")
public class AdminNoteController {

    private final NoteService noteService;

    public AdminNoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<NoteResponse> allNotes() {
        return noteService.findAllNotes();
    }
}

package com.example.securenotes.repository;

import com.example.securenotes.model.SecureNote;
import com.example.securenotes.model.SecurityLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SecureNoteRepository extends JpaRepository<SecureNote, Long> {

    List<SecureNote> findBySecurityLevel(SecurityLevel level);

    List<SecureNote> findByOwnerUsername(String username);
}

package com.example.securenotes.config;

import com.example.securenotes.model.Role;
import com.example.securenotes.model.SecureNote;
import com.example.securenotes.model.SecurityLevel;
import com.example.securenotes.model.User;
import com.example.securenotes.repository.SecureNoteRepository;
import com.example.securenotes.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SecureNoteRepository noteRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           SecureNoteRepository noteRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.noteRepository = noteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = createUser("admin", "admin123", Role.ADMIN);
        User alice = createUser("alice", "alice123", Role.USER);
        User bob = createUser("bob", "bob123", Role.USER);

        noteRepository.saveAll(List.of(
                new SecureNote("Alice's shopping list", "Milk, eggs, bread", SecurityLevel.PUBLIC, alice),
                new SecureNote("Alice's book recommendations", "Clean Code, Effective Java", SecurityLevel.PUBLIC, alice),
                new SecureNote("Alice's diary", "Today I learned Spring Security.", SecurityLevel.PRIVATE, alice),
                new SecureNote("Bob's meeting notes", "Team sync moved to Friday.", SecurityLevel.PUBLIC, bob),
                new SecureNote("Bob's bank PIN hint", "Birthday of the cat.", SecurityLevel.PRIVATE, bob),
                new SecureNote("Admin maintenance plan", "Rotate secrets next month.", SecurityLevel.PRIVATE, admin)
        ));
    }

    private User createUser(String username, String rawPassword, Role role) {
        return userRepository.save(new User(username, passwordEncoder.encode(rawPassword), role));
    }
}

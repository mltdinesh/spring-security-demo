package com.example.securenotes.repository;

import com.example.securenotes.model.Role;
import com.example.securenotes.model.SecureNote;
import com.example.securenotes.model.SecurityLevel;
import com.example.securenotes.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @DataJpaTest does not run CommandLineRunners, so the test seeds its own data
 * (mirroring DataInitializer's notes).
 */
@DataJpaTest
class SecureNoteRepositoryTest {

    private final SecureNoteRepository noteRepository;
    private final TestEntityManager em;

    @Autowired
    SecureNoteRepositoryTest(SecureNoteRepository noteRepository, TestEntityManager em) {
        this.noteRepository = noteRepository;
        this.em = em;
    }

    @BeforeEach
    void setUp() {
        User admin = em.persist(new User("admin", "x", Role.ADMIN));
        User alice = em.persist(new User("alice", "x", Role.USER));
        User bob = em.persist(new User("bob", "x", Role.USER));

        em.persist(new SecureNote("a1", "c", SecurityLevel.PUBLIC, alice));
        em.persist(new SecureNote("a2", "c", SecurityLevel.PUBLIC, alice));
        em.persist(new SecureNote("a3", "c", SecurityLevel.PRIVATE, alice));
        em.persist(new SecureNote("b1", "c", SecurityLevel.PUBLIC, bob));
        em.persist(new SecureNote("b2", "c", SecurityLevel.PRIVATE, bob));
        em.persist(new SecureNote("ad1", "c", SecurityLevel.PRIVATE, admin));
        em.flush();
        em.clear();
    }

    @Test
    void findBySecurityLevel_public_returnsThreeNotes() {
        List<SecureNote> notes = noteRepository.findBySecurityLevel(SecurityLevel.PUBLIC);

        assertThat(notes).hasSize(3)
                .allMatch(n -> n.getSecurityLevel() == SecurityLevel.PUBLIC);
    }

    @Test
    void findByOwnerUsername_alice_returnsThreeNotes() {
        List<SecureNote> notes = noteRepository.findByOwnerUsername("alice");

        assertThat(notes).hasSize(3)
                .extracting(SecureNote::getTitle)
                .containsExactlyInAnyOrder("a1", "a2", "a3");
    }
}

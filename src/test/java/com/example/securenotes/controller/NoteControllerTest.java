package com.example.securenotes.controller;

import com.example.securenotes.model.SecureNote;
import com.example.securenotes.model.SecurityLevel;
import com.example.securenotes.repository.SecureNoteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs against the data seeded by DataInitializer, through the real security
 * filter chain (HTTP Basic). Each test rolls back its changes.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NoteControllerTest {

    private static final RequestPostProcessor ALICE = httpBasic("alice", "alice123");
    private static final RequestPostProcessor BOB = httpBasic("bob", "bob123");
    private static final RequestPostProcessor ADMIN = httpBasic("admin", "admin123");

    private static final String VALID_BODY =
            "{\"title\":\"New note\",\"content\":\"text\",\"securityLevel\":\"PRIVATE\"}";

    private final MockMvc mvc;
    private final SecureNoteRepository noteRepository;

    @Autowired
    NoteControllerTest(MockMvc mvc, SecureNoteRepository noteRepository) {
        this.mvc = mvc;
        this.noteRepository = noteRepository;
    }

    private Long noteId(String owner, SecurityLevel level) {
        return noteRepository.findByOwnerUsername(owner).stream()
                .filter(n -> n.getSecurityLevel() == level)
                .map(SecureNote::getId)
                .findFirst()
                .orElseThrow();
    }

    // --- authentication ---

    @Test
    void myNotes_withoutCredentials_returns401WithJsonBody() throws Exception {
        mvc.perform(get("/api/notes/my-notes"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Basic")))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void wrongPassword_returns401() throws Exception {
        mvc.perform(get("/api/notes/my-notes").with(httpBasic("alice", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    // --- reads ---

    @Test
    void publicNotes_withoutCredentials_returnsAllPublicNotes() throws Exception {
        mvc.perform(get("/api/notes/public/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void publicNotes_returnsAllPublicNotes() throws Exception {
        mvc.perform(get("/api/notes/public/all").with(BOB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void myNotes_returnsOnlyOwnNotes() throws Exception {
        mvc.perform(get("/api/notes/my-notes").with(ALICE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[*].owner").value(org.hamcrest.Matchers.everyItem(
                        org.hamcrest.Matchers.is("alice"))));
    }

    @Test
    void otherUsersPublicNote_isReadable() throws Exception {
        mvc.perform(get("/api/notes/{id}", noteId("bob", SecurityLevel.PUBLIC)).with(ALICE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner").value("bob"));
    }

    @Test
    void otherUsersPrivateNote_returns403() throws Exception {
        mvc.perform(get("/api/notes/{id}", noteId("bob", SecurityLevel.PRIVATE)).with(ALICE))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanReadAnyPrivateNote() throws Exception {
        mvc.perform(get("/api/notes/{id}", noteId("bob", SecurityLevel.PRIVATE)).with(ADMIN))
                .andExpect(status().isOk());
    }

    @Test
    void missingNote_returns404() throws Exception {
        mvc.perform(get("/api/notes/{id}", 999_999).with(ALICE))
                .andExpect(status().isNotFound());
    }

    // --- create ---

    @Test
    void create_returns201WithLocationAndOwnerIsCurrentUser() throws Exception {
        mvc.perform(post("/api/notes").with(ALICE)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.owner").value("alice"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void create_withBlankTitle_returns400() throws Exception {
        mvc.perform(post("/api/notes").with(ALICE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \",\"securityLevel\":\"PUBLIC\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void create_withUnknownSecurityLevel_returns400() throws Exception {
        mvc.perform(post("/api/notes").with(ALICE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\",\"securityLevel\":\"SECRET\"}"))
                .andExpect(status().isBadRequest());
    }

    // --- update ---

    @Test
    void ownerCanUpdate() throws Exception {
        mvc.perform(put("/api/notes/{id}", noteId("alice", SecurityLevel.PRIVATE)).with(ALICE)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New note"));
    }

    @Test
    void nonOwnerCannotUpdatePublicNote() throws Exception {
        mvc.perform(put("/api/notes/{id}", noteId("alice", SecurityLevel.PUBLIC)).with(BOB)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanUpdateOthersNote() throws Exception {
        mvc.perform(put("/api/notes/{id}", noteId("alice", SecurityLevel.PRIVATE)).with(ADMIN)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New note"))
                .andExpect(jsonPath("$.owner").value("alice"));
    }

    @Test
    void updateMissingNote_returns404() throws Exception {
        mvc.perform(put("/api/notes/{id}", 999_999).with(ALICE)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    // --- delete ---

    @Test
    void ownerCanDelete() throws Exception {
        mvc.perform(delete("/api/notes/{id}", noteId("alice", SecurityLevel.PRIVATE)).with(ALICE))
                .andExpect(status().isNoContent());
    }

    @Test
    void nonOwnerCannotDelete() throws Exception {
        mvc.perform(delete("/api/notes/{id}", noteId("alice", SecurityLevel.PUBLIC)).with(BOB))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanDeleteOthersNote() throws Exception {
        mvc.perform(delete("/api/notes/{id}", noteId("bob", SecurityLevel.PRIVATE)).with(ADMIN))
                .andExpect(status().isNoContent());
    }

    // --- admin list ---

    @Test
    void adminList_forAdmin_returnsAllNotes() throws Exception {
        mvc.perform(get("/api/notes/admin/all").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6));
    }

    @Test
    void adminList_forUser_returns403WithJsonBody() throws Exception {
        mvc.perform(get("/api/notes/admin/all").with(ALICE))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void adminList_withoutCredentials_returns401() throws Exception {
        mvc.perform(get("/api/notes/admin/all"))
                .andExpect(status().isUnauthorized());
    }
}

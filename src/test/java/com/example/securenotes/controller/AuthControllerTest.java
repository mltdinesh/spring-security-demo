package com.example.securenotes.controller;

import com.example.securenotes.model.Role;
import com.example.securenotes.model.User;
import com.example.securenotes.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Registration through the real security filter chain. Each test rolls back its changes. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    private static final String REGISTER = "/api/auth/register";

    private final MockMvc mvc;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    AuthControllerTest(MockMvc mvc, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.mvc = mvc;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private ResultActions register(String json) throws Exception {
        return mvc.perform(post(REGISTER).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void register_returns201WithUserAndNoPassword() throws Exception {
        register("{\"username\":\"carol\",\"password\":\"carol1234\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value("carol"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void register_existingUsername_returns409WithJsonBody() throws Exception {
        register("{\"username\":\"alice\",\"password\":\"another123\"}")
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Username already taken: alice"));
    }

    @Test
    void register_tooShortFields_returns400WithErrorPerField() throws Exception {
        register("{\"username\":\"ab\",\"password\":\"short\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void register_blankFields_returns400WithErrorPerField() throws Exception {
        register("{\"username\":\"\",\"password\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void register_invalidCharactersInUsername_returns400() throws Exception {
        register("{\"username\":\"bad name!\",\"password\":\"password123\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").exists());
    }

    @Test
    void register_withRoleAdminInBody_stillCreatesUser() throws Exception {
        register("{\"username\":\"mallory\",\"password\":\"mallory123\",\"role\":\"ADMIN\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"));

        assertThat(userRepository.findByUsername("mallory")).get()
                .extracting(User::getRole).isEqualTo(Role.USER);
    }

    @Test
    void registeredUser_canLogInWithHttpBasic() throws Exception {
        register("{\"username\":\"dave\",\"password\":\"dave12345\"}")
                .andExpect(status().isCreated());

        mvc.perform(get("/api/notes/my-notes").with(httpBasic("dave", "dave12345")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void register_storesBcryptHashNotRawPassword() throws Exception {
        register("{\"username\":\"erin\",\"password\":\"erin12345\"}")
                .andExpect(status().isCreated());

        String stored = userRepository.findByUsername("erin").orElseThrow().getPassword();
        assertThat(stored).isNotEqualTo("erin12345").startsWith("$2");
        assertThat(passwordEncoder.matches("erin12345", stored)).isTrue();
    }
}

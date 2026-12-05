package com.dannyperez23.triVial;

import com.dannyperez23.triVial.model.User;
import com.dannyperez23.triVial.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class SignupIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void signup_storesLowercasedUserWithBcryptHash_whenValid() throws Exception {

        String body = """
                {"username": "JohnDoe", "email": "JohnDoe@example.com", "password": "password123"}
                """;

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        User saved = userRepository.findByUsernameOrEmail("johndoe", "johndoe@example.com").orElseThrow();
        assertEquals("johndoe", saved.getUsername());
        assertEquals("johndoe@example.com", saved.getEmail());
        assertNotEquals("password123", saved.getPasswordHash());
        assertTrue(passwordEncoder.matches("password123", saved.getPasswordHash()));
    }

    @Test
    void signup_returns409_whenUsernameIsTaken() throws Exception {
        String signup1 = """
                {"username": "johndoe", "email": "JohnDoe@example.com", "password": "password123"}
                """;
        String signup2 = """
                {"username": "JOHNDOE", "email": "JaneDoe@example.com", "password": "password123"}
                """;
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signup1))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signup2))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("username"));
        assertEquals(1, userRepository.count());

    }

    @Test
    void signup_returns409_whenEmailIsTaken() throws Exception {
        String signup1 = """
                {"username": "johndoe", "email": "JohnDoe@example.com", "password": "password123"}
                """;
        String signup2 = """
                {"username": "janedoe", "email": "johndoe@example.com", "password": "password123"}
                """;
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signup1))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signup2))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("email"));
        assertEquals(1, userRepository.count());

    }

    @Test
    void signup_returns201_whenPasswordIs72Bytes() throws Exception {
        // 18 emoji = 36 characters = 72 bytes
        String password = "😀".repeat(18);
        String body = String.format("""
                {"username": "JohnDoe", "email": "JohnDoe@example.com", "password": "%s"}
                """, password);

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        User saved = userRepository.findByUsernameOrEmail("johndoe", "johndoe@example.com").orElseThrow();
        assertEquals("johndoe", saved.getUsername());
        assertEquals("johndoe@example.com", saved.getEmail());
        assertNotEquals(password, saved.getPasswordHash());
        assertTrue(passwordEncoder.matches(password, saved.getPasswordHash()));
    }

    @Test
    void request_returns403_whenPathIsNotPublicAndNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/auth/elsewhere"))
                .andExpect(status().isForbidden());
    }
}

package com.dannyperez23.triVial.controller;

import com.dannyperez23.triVial.config.SecurityConfig;
import com.dannyperez23.triVial.dto.UserResponse;
import com.dannyperez23.triVial.exception.DuplicateFieldException;
import com.dannyperez23.triVial.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    static Stream<Arguments> validSignups() {
        return Stream.of(
                // username
                Arguments.of("jon", "johndoe@example.com", "password123"),
                Arguments.of("j".repeat(20), "johndoe@example.com", "password"),

                // email
                // 64 + 1 + 63 + 1 + 63 + 1 + 57 + 4 = 254 characters (the max)
                Arguments.of("johndoe", "j".repeat(64) + "@" + "a".repeat(63) + "." + "b".repeat(63) + "." + "c".repeat(57) + ".com",
                        "password"),

                // password
                Arguments.of("johndoe", "johndoe@example.com", "password"),
                Arguments.of("johndoe", "johndoe@example.com", "p".repeat(64)),
                // 18 emoji = 36 characters = 72 bytes
                Arguments.of("johndoe", "johndoe@example.com", "😀".repeat(18))
        );
    }

    static Stream<Arguments> invalidSignups() {
        return Stream.of(
                // username
                Arguments.of("jo", "johndoe@example.com", "password123", "username", "Username must be 3-20 characters"),
                Arguments.of("j".repeat(21), "johndoe@example.com", "password123", "username", "Username must be 3-20 characters"),
                Arguments.of("j@hndoe", "johndoe@example.com", "password123", "username", "Username can only contain letters, numbers, and underscores"),
                Arguments.of("john doe", "johndoe@example.com", "password123", "username", "Username can only contain letters, numbers, and underscores"),
                Arguments.of("", "johndoe@example.com", "password123", "username", "Username is required"),

                // email
                Arguments.of("johndoe", "johndoeexampl.com", "password123", "email", "Email must be a valid address"),
                // 64 + 1 + 63 + 1 + 63 + 1 + 58 + 4 = 255 characters (one over max)
                Arguments.of("johndoe", "j".repeat(64) + "@" + "a".repeat(63) + "." + "b".repeat(63) + "." + "c".repeat(58) + ".com",
                        "password123", "email", "Email must be 254 characters or fewer"),
                Arguments.of("johndoe", "", "password123", "email", "Email is required"),

                // password
                Arguments.of("johndoe", "johndoe@example.com", "psswrd1", "password", "Password must be 8-64 characters"),
                Arguments.of("johndoe", "johndoe@example.com", "p".repeat(65), "password", "Password must be 8-64 characters"),
                Arguments.of("johndoe", "johndoe@example.com", "", "password", "Password is required"),
                // 19 emojis = 38 characters = 76 bytes
                Arguments.of("johndoe", "johndoe@example.com", "😀".repeat(19), "password", "Password is too long")
        );
    }

    @Test
    void signup_returns201WithUserAndNoPassword_whenValid() throws Exception {

        when(userService.signup(any()))
                .thenReturn(new UserResponse(1L, "johndoe", "johndoe@example.com"));
        String body = """
                {"username": "johndoe", "email": "johndoe@example.com", "password": "password123"}
                """;

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("johndoe"))
                .andExpect(jsonPath("$.email").value("johndoe@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @ParameterizedTest
    @MethodSource("validSignups")
    void signup_returns201_whenFieldsAtBoundary(String username, String email, String password) throws Exception {

        when(userService.signup(any()))
                .thenReturn(new UserResponse(1L, username, email));
        String body = """
                {"username": "%s", "email": "%s", "password": "%s"}
                """.formatted(username, email, password);

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        verify(userService).signup(any());
    }

    @Test
    void signup_returns409WithDuplicateFieldError_whenServiceReportsDuplicate() throws Exception {

        when(userService.signup(any()))
                .thenThrow(new DuplicateFieldException("username", "Username is already taken"));
        String body = """
                {"username": "johndoe", "email": "johndoe@example.com", "password": "password123"}
                """;

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errors[0].field").value("username"))
                .andExpect(jsonPath("$.errors[0].message").value("Username is already taken"));
    }

    @Test
    void signup_returns400_whenMultipleFieldsBreakRules() throws Exception {

        String body = """
                {"username": "jo", "email": "johndoe.com", "password": "psswrd"}
                """;

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[*].field", hasItem("username")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("email")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("password")));

        verify(userService, never()).signup(any());
    }

    @ParameterizedTest
    @MethodSource("invalidSignups")
    void signup_returns400_whenFieldBreaksRule(String username, String email, String password,
                                               String expectedField, String expectedMessage) throws Exception {
        String body = """
                {"username": "%s", "email": "%s", "password": "%s"}
                """.formatted(username, email, password);

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[*].field", hasItem(expectedField)))
                .andExpect(jsonPath("$.errors[*].message", hasItem(expectedMessage)));

        verify(userService, never()).signup(any());
    }

}
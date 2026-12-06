package com.dannyperez23.triVial.service;

import com.dannyperez23.triVial.dto.SignupRequest;
import com.dannyperez23.triVial.dto.UserResponse;
import com.dannyperez23.triVial.exception.DuplicateFieldException;
import com.dannyperez23.triVial.model.User;
import com.dannyperez23.triVial.repository.UserRepository;
import net.bytebuddy.asm.Advice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void signup_throwsDuplicateFieldException_whenUsernameTaken() {

        SignupRequest request = new SignupRequest("johndoe", "johndoe@example.com", "password123");
        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        DuplicateFieldException ex = assertThrows(DuplicateFieldException.class, () ->
                userService.signup(request));

        assertEquals("username", ex.getField());
        verify(userRepository, never()).save(any());
    }

    @Test
    void signup_throwsDuplicateFieldException_whenEmailTaken() {

        SignupRequest request = new SignupRequest("johndoe", "johndoe@example.com", "password123");
        when(userRepository.existsByEmail("johndoe@example.com")).thenReturn(true);

        DuplicateFieldException ex = assertThrows(DuplicateFieldException.class, () ->
                userService.signup(request));

        assertEquals("email", ex.getField());
        verify(userRepository, never()).save(any());
    }

    @Test
    void signup_throwsDuplicateFieldException_whenUsernameTakenDifferentCase() {

        SignupRequest request = new SignupRequest("JOHNDOE", "johndoe@example.com", "password123");
        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        DuplicateFieldException ex = assertThrows(DuplicateFieldException.class, () ->
                userService.signup(request));

        assertEquals("username", ex.getField());
        verify(userRepository).existsByUsername("johndoe");
    }

    @Test
    void signup_throwsDuplicateFieldException_whenEmailTakenDifferentCase() {

        SignupRequest request = new SignupRequest("johndoe", "JOHNDOE@example.com", "password123");
        when(userRepository.existsByEmail("johndoe@example.com")).thenReturn(true);

        DuplicateFieldException ex = assertThrows(DuplicateFieldException.class, () ->
                userService.signup(request));

        assertEquals("email", ex.getField());
        verify(userRepository).existsByEmail("johndoe@example.com");
    }

    @Test
    void signup_savesLowerCaseUserWithHashedPassword_whenValid() {

        SignupRequest request = new SignupRequest("JOHNDOE", "JOHNDOE@example.com", "password123");
        when(passwordEncoder.encode("password123")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.signup(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User savedUser = captor.getValue();

        assertEquals("johndoe", savedUser.getUsername());
        assertEquals("johndoe@example.com", savedUser.getEmail());
        assertEquals("hashed-password", savedUser.getPasswordHash());

        assertEquals("johndoe", response.username());
        assertEquals("johndoe@example.com", response.email());
    }
}
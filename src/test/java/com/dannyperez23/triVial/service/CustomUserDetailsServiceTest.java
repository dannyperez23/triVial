package com.dannyperez23.triVial.service;

import com.dannyperez23.triVial.model.User;
import com.dannyperez23.triVial.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loadUserByUsername_returnsUserDetails_whenUsernameExists() {
        User user = new User("johndoe", "johndoe@example.com", "hashed-password");
        when(userRepository.findByUsernameOrEmail("johndoe", "johndoe")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailsService.loadUserByUsername("johndoe");

        assertEquals("johndoe", result.getUsername());
        assertEquals("hashed-password", result.getPassword());
    }

    @Test
    void loadUserByUsername_returnsUserDetails_whenEmailExists() {
        User user = new User("johndoe", "johndoe@example.com", "hashed-password");
        when(userRepository.findByUsernameOrEmail("johndoe@example.com", "johndoe@example.com")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailsService.loadUserByUsername("johndoe@example.com");

        assertEquals("johndoe", result.getUsername());
        assertEquals("hashed-password", result.getPassword());
    }

    @Test
    void loadUserByUsername_returnsUserDetails_whenUsernameDifferentCase() {
        User user = new User("johndoe", "johndoe@example.com", "hashed-password");
        when(userRepository.findByUsernameOrEmail("johndoe", "johndoe")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailsService.loadUserByUsername("JOHNDOE");

        assertEquals("johndoe", result.getUsername());
        assertEquals("hashed-password", result.getPassword());
    }

    @Test
    void loadUserByUsername_returnsUserDetails_whenEmailDifferentCase() {
        User user = new User("johndoe", "johndoe@example.com", "hashed-password");
        when(userRepository.findByUsernameOrEmail("johndoe@example.com", "johndoe@example.com")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailsService.loadUserByUsername("JOHNDOE@EXAMPLE.COM");

        assertEquals("johndoe", result.getUsername());
        assertEquals("hashed-password", result.getPassword());
    }

    @Test
    void loadUserByUsername_throwsUsernameNotFoundException_whenUserUnknown() {
        when(userRepository.findByUsernameOrEmail("unknown", "unknown")).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                customUserDetailsService.loadUserByUsername("unknown"));

        assertEquals("Invalid username or password", ex.getMessage());
    }
}

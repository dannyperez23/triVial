package com.dannyperez23.triVial.service;

import com.dannyperez23.triVial.dto.SignupRequest;
import com.dannyperez23.triVial.dto.UserResponse;
import com.dannyperez23.triVial.exception.DuplicateFieldException;
import com.dannyperez23.triVial.model.User;
import com.dannyperez23.triVial.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse signup(SignupRequest request) {
        // Lowercase before the duplicate checks: users are stored lowercase, so "John" must match an existing "john"
        String username = request.username().toLowerCase(Locale.ROOT);
        String email = request.email().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateFieldException("username", "Username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateFieldException("email", "Email is already taken");
        }

        User newUser = new User(username, email, passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(newUser);

        return new UserResponse(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
    }

}

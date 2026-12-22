package com.example.securenotes.service;

import com.example.securenotes.dto.RegisterRequest;
import com.example.securenotes.dto.UserResponse;
import com.example.securenotes.exception.UsernameAlreadyExistsException;
import com.example.securenotes.model.Role;
import com.example.securenotes.model.User;
import com.example.securenotes.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Creates a new account. Self-registered users always get Role.USER. */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username);
        }
        User user = new User(username, passwordEncoder.encode(request.password()), Role.USER);
        try {
            // flush now so a unique-constraint violation surfaces here, not at commit
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            // another request registered the same name between the check and the insert
            throw new UsernameAlreadyExistsException(username);
        }
    }
}

package com.example.securenotes.dto;

import com.example.securenotes.model.Role;
import com.example.securenotes.model.User;

/** Public view of a user. Never carries the password. */
public record UserResponse(Long id, String username, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole());
    }
}

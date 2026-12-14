package com.example.demo.identity;

import com.example.demo.identity.AppUser;
import com.example.demo.identity.Role;
import java.util.Set;

public record UserResponse(Long id, String username, Set<Role> roles) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername(), Set.copyOf(user.getRoles()));
    }
}

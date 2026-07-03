package com.nonan.feature.user.service;

import com.nonan.feature.user.dto.UserResponse;
import com.nonan.feature.user.dto.UserUpdateRequest;

import java.util.UUID;

public interface UserService {
    UserResponse getCurrentUser(UUID userId);
    UserResponse getUserById(UUID userId);
    UserResponse updateUser(UUID userId, UserUpdateRequest request);
    void updateAvatar(UUID userId, String avatarUrl);
}

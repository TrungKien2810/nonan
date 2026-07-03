package com.nonan.feature.user.mapper;

import com.nonan.feature.user.dto.UserResponse;
import com.nonan.feature.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}

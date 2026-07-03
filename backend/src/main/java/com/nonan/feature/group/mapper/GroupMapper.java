package com.nonan.feature.group.mapper;

import com.nonan.feature.group.dto.GroupResponse;
import com.nonan.feature.group.entity.Group;
import com.nonan.feature.user.mapper.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface GroupMapper {
    @Mapping(target = "memberCount", expression = "java(group.getMembers() != null ? group.getMembers().size() : 0)")
    @Mapping(target = "currentUserRole", ignore = true)
    GroupResponse toResponse(Group group);
}

package com.nonan.feature.group.mapper;

import com.nonan.feature.group.dto.GroupResponse;
import com.nonan.feature.group.entity.Group;
import com.nonan.feature.user.mapper.UserMapper;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T13:59:28+0700",
    comments = "version: 1.6.3, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class GroupMapperImpl implements GroupMapper {

    @Autowired
    private UserMapper userMapper;

    @Override
    public GroupResponse toResponse(Group group) {
        if ( group == null ) {
            return null;
        }

        GroupResponse.GroupResponseBuilder groupResponse = GroupResponse.builder();

        groupResponse.avatarUrl( group.getAvatarUrl() );
        groupResponse.createdAt( group.getCreatedAt() );
        groupResponse.createdBy( userMapper.toResponse( group.getCreatedBy() ) );
        groupResponse.description( group.getDescription() );
        groupResponse.id( group.getId() );
        groupResponse.inviteCode( group.getInviteCode() );
        groupResponse.name( group.getName() );

        groupResponse.memberCount( group.getMembers() != null ? group.getMembers().size() : 0 );

        return groupResponse.build();
    }
}

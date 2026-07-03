package com.nonan.feature.group.mapper;

import com.nonan.feature.group.dto.GroupResponse;
import com.nonan.feature.group.entity.Group;
import com.nonan.feature.user.mapper.UserMapper;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T14:08:00+0700",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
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

        groupResponse.id( group.getId() );
        groupResponse.name( group.getName() );
        groupResponse.description( group.getDescription() );
        groupResponse.avatarUrl( group.getAvatarUrl() );
        groupResponse.inviteCode( group.getInviteCode() );
        groupResponse.createdBy( userMapper.toResponse( group.getCreatedBy() ) );
        groupResponse.createdAt( group.getCreatedAt() );

        groupResponse.memberCount( group.getMembers() != null ? group.getMembers().size() : 0 );

        return groupResponse.build();
    }
}

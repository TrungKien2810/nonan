package com.nonan.feature.moment.mapper;

import com.nonan.feature.group.entity.Group;
import com.nonan.feature.moment.dto.MomentDetailResponse;
import com.nonan.feature.moment.dto.MomentResponse;
import com.nonan.feature.moment.entity.Moment;
import com.nonan.feature.user.mapper.UserMapper;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T13:59:28+0700",
    comments = "version: 1.6.3, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class MomentMapperImpl implements MomentMapper {

    @Autowired
    private UserMapper userMapper;

    @Override
    public MomentResponse toResponse(Moment moment) {
        if ( moment == null ) {
            return null;
        }

        MomentResponse.MomentResponseBuilder momentResponse = MomentResponse.builder();

        momentResponse.groupId( momentGroupId( moment ) );
        momentResponse.createdBy( userMapper.toResponse( moment.getCreatedBy() ) );
        momentResponse.description( moment.getDescription() );
        momentResponse.id( moment.getId() );
        momentResponse.imageUrl( moment.getImageUrl() );
        momentResponse.location( moment.getLocation() );
        momentResponse.momentDate( moment.getMomentDate() );
        momentResponse.title( moment.getTitle() );

        momentResponse.participantCount( moment.getParticipants() != null ? moment.getParticipants().size() : 0 );

        return momentResponse.build();
    }

    @Override
    public MomentDetailResponse toDetailResponse(Moment moment) {
        if ( moment == null ) {
            return null;
        }

        MomentDetailResponse.MomentDetailResponseBuilder momentDetailResponse = MomentDetailResponse.builder();

        momentDetailResponse.groupId( momentGroupId( moment ) );
        momentDetailResponse.createdBy( userMapper.toResponse( moment.getCreatedBy() ) );
        momentDetailResponse.description( moment.getDescription() );
        momentDetailResponse.id( moment.getId() );
        momentDetailResponse.imageUrl( moment.getImageUrl() );
        momentDetailResponse.location( moment.getLocation() );
        momentDetailResponse.momentDate( moment.getMomentDate() );
        momentDetailResponse.title( moment.getTitle() );

        return momentDetailResponse.build();
    }

    private UUID momentGroupId(Moment moment) {
        Group group = moment.getGroup();
        if ( group == null ) {
            return null;
        }
        return group.getId();
    }
}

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
    date = "2026-07-03T14:08:00+0700",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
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
        momentResponse.id( moment.getId() );
        momentResponse.title( moment.getTitle() );
        momentResponse.description( moment.getDescription() );
        momentResponse.imageUrl( moment.getImageUrl() );
        momentResponse.location( moment.getLocation() );
        momentResponse.momentDate( moment.getMomentDate() );
        momentResponse.createdBy( userMapper.toResponse( moment.getCreatedBy() ) );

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
        momentDetailResponse.id( moment.getId() );
        momentDetailResponse.title( moment.getTitle() );
        momentDetailResponse.description( moment.getDescription() );
        momentDetailResponse.imageUrl( moment.getImageUrl() );
        momentDetailResponse.location( moment.getLocation() );
        momentDetailResponse.momentDate( moment.getMomentDate() );
        momentDetailResponse.createdBy( userMapper.toResponse( moment.getCreatedBy() ) );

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

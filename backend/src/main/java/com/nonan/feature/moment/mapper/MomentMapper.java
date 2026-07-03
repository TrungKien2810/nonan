package com.nonan.feature.moment.mapper;

import com.nonan.feature.moment.dto.MomentDetailResponse;
import com.nonan.feature.moment.dto.MomentResponse;
import com.nonan.feature.moment.entity.Moment;
import com.nonan.feature.user.mapper.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface MomentMapper {
    
    @Mapping(target = "groupId", source = "group.id")
    @Mapping(target = "participantCount", expression = "java(moment.getParticipants() != null ? moment.getParticipants().size() : 0)")
    MomentResponse toResponse(Moment moment);

    @Mapping(target = "groupId", source = "group.id")
    @Mapping(target = "participants", ignore = true)
    MomentDetailResponse toDetailResponse(Moment moment);
}

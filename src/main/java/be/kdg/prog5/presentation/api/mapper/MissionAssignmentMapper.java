package be.kdg.prog5.presentation.api.mapper;

import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.presentation.api.dto.MissionAssignmentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MissionAssignmentMapper {
    @Mapping(target = "astronautId", source = "astronaut.id")
    @Mapping(target = "astronautName", source = "astronaut.fullName")
    @Mapping(target = "ownerUsername", source = "owner.username")
    MissionAssignmentDto toMissionAssignmentDto(MissionAssignment assignment);

    List<MissionAssignmentDto> toMissionAssignmentDtoList(List<MissionAssignment> assignments);
}

package be.kdg.prog5.presentation.api.mapper;

import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.presentation.api.dto.AstronautDto;
import be.kdg.prog5.presentation.api.dto.NewAstronautDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AstronautMapper {
    AstronautDto toAstronautDto(Astronaut astronaut);

    List<AstronautDto> toAstronautDtoList(List<Astronaut> astronauts);

    default Astronaut toAstronaut(NewAstronautDto astronautDto) {
        return new Astronaut(
                astronautDto.fullName(),
                astronautDto.birthDate(),
                astronautDto.missionsCompleted(),
                astronautDto.salary(),
                astronautDto.specialization(),
                astronautDto.active(),
                null);
    }
}

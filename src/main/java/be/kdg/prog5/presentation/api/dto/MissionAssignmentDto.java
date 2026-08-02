package be.kdg.prog5.presentation.api.dto;

import be.kdg.prog5.domain.CrewRole;

public record MissionAssignmentDto(
        int id,
        int astronautId,
        String astronautName,
        CrewRole role,
        int crewPosition,
        String ownerUsername
) {
}

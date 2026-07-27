package be.kdg.prog5.presentation.api.dto;

import be.kdg.prog5.domain.CrewRole;
import jakarta.validation.constraints.Positive;

public record UpdateMissionAssignmentDto(
        CrewRole role,
        @Positive Integer crewPosition
) {
}

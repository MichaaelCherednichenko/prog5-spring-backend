package be.kdg.prog5.presentation.api.dto;

import be.kdg.prog5.domain.CrewRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NewMissionAssignmentDto(
        @NotNull Integer astronautId,
        @NotNull CrewRole role,
        @Positive int crewPosition
) {
}

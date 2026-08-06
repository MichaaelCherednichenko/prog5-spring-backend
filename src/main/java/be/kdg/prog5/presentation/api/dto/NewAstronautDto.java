package be.kdg.prog5.presentation.api.dto;

import be.kdg.prog5.domain.AstronautSpecialization;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record NewAstronautDto(
        @NotBlank @Size(min = 3, max = 100) String fullName,
        @NotNull @Past LocalDate birthDate,
        @PositiveOrZero int missionsCompleted,
        @PositiveOrZero double salary,
        @NotNull AstronautSpecialization specialization,
        boolean active
) {
}

package be.kdg.prog5.presentation.api.dto;

import be.kdg.prog5.domain.AstronautSpecialization;

import java.time.LocalDate;

public record AstronautDto(
        int id,
        String fullName,
        LocalDate birthDate,
        int missionsCompleted,
        double salary,
        AstronautSpecialization specialization,
        boolean active
) {
}

package be.kdg.prog5.presentation.viewmodels;

import be.kdg.prog5.domain.AstronautSpecialization;

import java.time.LocalDate;
import jakarta.validation.constraints.*;

public class AstronautViewModel {
    @NotBlank(message = "name is mandatory")
    @Size(min=3, max=100, message = "name should have length between 3 and 100")
    private String fullName;
    @NotNull(message = "birthdate is mandatory")
    @Past(message = "birthdate should be in the past")
    private LocalDate birthDate;
    @PositiveOrZero(message = "completed missions should not be negative")
    private int missionsCompleted;
    @PositiveOrZero(message = "salary should not be negative")
    private double salary;
    private AstronautSpecialization specialization;
    private boolean active;

    public AstronautViewModel() {}

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public int getMissionsCompleted() {
        return missionsCompleted;
    }

    public void setMissionsCompleted(int missionsCompleted) {
        this.missionsCompleted = missionsCompleted;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public AstronautSpecialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(AstronautSpecialization specialization) {
        this.specialization = specialization;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

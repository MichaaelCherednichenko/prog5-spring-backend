package be.kdg.prog5.presentation.viewmodels;

import be.kdg.prog5.domain.MissionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class MissionViewModel {
    private Integer astronautId;
    @NotBlank(message = "name is mandatory")
    @Size(min=3, max=100, message = "name should have length between 3 and 100")
    private String name;
    private MissionType missionType;
    @NotNull(message = "launch date is mandatory")
    private LocalDate launchDate;
    @PositiveOrZero(message = "duration should not be negative")
    private int durationDays;
    @PositiveOrZero(message = "budget should not be negative")
    private double budget;
    private boolean success;
    private AstronautViewModel astronaut;

    public MissionViewModel() {
        astronaut = new AstronautViewModel();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MissionType getMissionType() {
        return missionType;
    }

    public void setMissionType(MissionType missionType) {
        this.missionType = missionType;
    }

    public LocalDate getLaunchDate() {
        return launchDate;
    }

    public void setLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(int durationDays) {
        this.durationDays = durationDays;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public AstronautViewModel getAstronaut() {
        return astronaut;
    }

    public Integer getAstronautId() {
        return astronautId;
    }

    public void setAstronautId(Integer astronautId) {
        this.astronautId = astronautId;
    }
}

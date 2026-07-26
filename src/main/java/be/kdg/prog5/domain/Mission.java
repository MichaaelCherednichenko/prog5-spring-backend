package be.kdg.prog5.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mission")
public class Mission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "mission_type", nullable = false, length = 30)
    private MissionType missionType;

    @Column(name = "launch_date", nullable = false)
    private LocalDate launchDate;

    @Column(name = "duration_days", nullable = false)
    private int durationDays;

    private double budget;
    private boolean success;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spacecraft_id")
    private Spacecraft spacecraft;

    @OneToMany(mappedBy = "mission", fetch = FetchType.LAZY)
    private List<MissionAssignment> assignments = new ArrayList<>();

    @Column(nullable = false)
    private String image;

    protected Mission() {
    }

    public Mission(String name, MissionType missionType, LocalDate launchDate, int durationDays, double budget,
                   boolean success, String image) {
        this.name = name;
        this.missionType = missionType;
        this.launchDate = launchDate;
        this.durationDays = durationDays;
        this.budget = budget;
        this.success = success;
        this.image = image == null ? "defaultmission.png" : image;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public MissionType getMissionType() {
        return missionType;
    }

    public LocalDate getLaunchDate() {
        return launchDate;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public double getBudget() {
        return budget;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSpacecraft(Spacecraft spacecraft) {
        this.spacecraft = spacecraft;
    }

    public Spacecraft getSpacecraft() {
        return spacecraft;
    }

    @Transient
    public List<Astronaut> getAstronauts() {
        return assignments.stream().map(MissionAssignment::getAstronaut).toList();
    }

    public List<MissionAssignment> getAssignments() {
        return assignments;
    }

    public String getImage() {
        return image;
    }

    @Override
    public String toString() {
        return String.format("%s [%d]", name, id);
    }
}

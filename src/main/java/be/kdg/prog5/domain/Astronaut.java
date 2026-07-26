package be.kdg.prog5.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table
public class Astronaut {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false)
    private int missionsCompleted;

    private double salary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AstronautSpecialization specialization;

    private boolean active;

    @OneToMany(mappedBy = "astronaut", fetch = FetchType.LAZY)
    private List<MissionAssignment> missionAssignments = new ArrayList<>();

    @Column(nullable = false)
    private String image;

    protected Astronaut() {
    }

    public Astronaut(String fullName, LocalDate birthDate, int missionsCompleted, double salary,
                     AstronautSpecialization specialization, boolean active, String image) {
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.missionsCompleted = missionsCompleted;
        this.salary = salary;
        this.specialization = specialization;
        this.active = active;
        this.image = image == null ? "defaultastronaut.png" : image;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public int getMissionsCompleted() {
        return missionsCompleted;
    }

    public double getSalary() {
        return salary;
    }

    public AstronautSpecialization getSpecialization() {
        return specialization;
    }

    public boolean isActive() {
        return active;
    }

    @Transient
    public List<Mission> getMissions() {
        return missionAssignments.stream().map(MissionAssignment::getMission).toList();
    }

    public List<MissionAssignment> getMissionAssignments() {
        return missionAssignments;
    }

    public String getImage() {
        return image;
    }

    @Override
    public String toString() {
        return String.format("%s [%d]", fullName, id);
    }
}

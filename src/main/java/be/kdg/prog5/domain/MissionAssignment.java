package be.kdg.prog5.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "mission_assignment", uniqueConstraints =
        @UniqueConstraint(name = "uk_assignment_mission_astronaut", columnNames = {"mission_id", "astronaut_id"}))
public class MissionAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "mission_id", nullable = false)
    private Mission mission;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "astronaut_id", nullable = false)
    private Astronaut astronaut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CrewRole role;

    @Column(name = "crew_position", nullable = false)
    private int crewPosition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private ApplicationUser owner;

    protected MissionAssignment() {
    }

    public MissionAssignment(
            Mission mission, Astronaut astronaut, CrewRole role, int crewPosition, ApplicationUser owner) {
        this.mission = mission;
        this.astronaut = astronaut;
        this.role = role;
        this.crewPosition = crewPosition;
        assignOwner(owner);
    }

    public int getId() {
        return id;
    }

    public Mission getMission() {
        return mission;
    }

    public Astronaut getAstronaut() {
        return astronaut;
    }

    public CrewRole getRole() {
        return role;
    }

    public int getCrewPosition() {
        return crewPosition;
    }

    public ApplicationUser getOwner() {
        return owner;
    }

    public void assignOwner(ApplicationUser owner) {
        this.owner = owner;
        owner.addMissionAssignment(this);
    }

    public void changeRole(CrewRole role) {
        this.role = role;
    }

    public void changeCrewPosition(int crewPosition) {
        this.crewPosition = crewPosition;
    }
}

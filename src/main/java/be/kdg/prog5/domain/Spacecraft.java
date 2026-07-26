package be.kdg.prog5.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "spacecraft")
public class Spacecraft {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 120)
    private String manufacturer;

    @Column(name = "crew_capacity", nullable = false)
    private int crewCapacity;

    private double cost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SpacecraftType type;

    private boolean operational;

    @OneToMany(mappedBy = "spacecraft", fetch = FetchType.LAZY)
    private Set<Mission> missions = new HashSet<>();

    protected Spacecraft() {
    }

    public Spacecraft(String name, String manufacturer, int crewCapacity, double cost, SpacecraftType type, boolean operational) {
        this.name = name;
        this.manufacturer = manufacturer;
        this.crewCapacity = crewCapacity;
        this.cost = cost;
        this.type = type;
        this.operational = operational;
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

    public String getManufacturer() {
        return manufacturer;
    }

    public int getCrewCapacity() {
        return crewCapacity;
    }

    public double getCost() {
        return cost;
    }

    public SpacecraftType getType() {
        return type;
    }

    public boolean isOperational() {
        return operational;
    }

    public Set<Mission> getMissions() {
        return missions;
    }

    public void addMission(Mission mission) {
        missions.add(mission);
    }

    @Override
    public String toString() {
        return String.format("%s [%d]", name, id);
    }
}

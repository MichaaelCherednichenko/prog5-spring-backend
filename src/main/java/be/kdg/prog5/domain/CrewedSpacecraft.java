package be.kdg.prog5.domain;

import jakarta.persistence.Entity;

@Entity
public class CrewedSpacecraft extends Spacecraft {
    private boolean lifeSupport;

    public boolean isLifeSupport() {
        return lifeSupport;
    }
}

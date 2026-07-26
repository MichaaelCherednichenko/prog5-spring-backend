package be.kdg.prog5.domain;

public enum AstronautSpecialization {
    PILOT, ENGINEER, SCIENTIST, COMMANDER, DOCTOR;

    @Override

    public String toString() {
        switch (this) {
            case PILOT: return "Pilot";
            case ENGINEER: return "Engineer";
            case SCIENTIST: return "Scientist";
            case COMMANDER: return "Commander";
            case DOCTOR: return "Doctor";
            default: return "";
        }
    }
}

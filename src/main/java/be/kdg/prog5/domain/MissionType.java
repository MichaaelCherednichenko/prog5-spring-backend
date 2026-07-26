package be.kdg.prog5.domain;

public enum MissionType {
    ORBITAL, LUNAR, MARS, DEEP_SPACE, OTHER;

    @Override

    public String toString() {
        switch (this) {
            case ORBITAL: return "Orbital";
            case LUNAR: return "Lunar";
            case MARS: return "Mars";
            case DEEP_SPACE: return "Deep Space";
            case OTHER: return "Other";
            default: return "";
        }
    }
}

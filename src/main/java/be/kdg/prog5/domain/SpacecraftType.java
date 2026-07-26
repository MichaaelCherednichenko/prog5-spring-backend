package be.kdg.prog5.domain;

public enum SpacecraftType {
    SHUTTLE, ROVER, LANDER, PROBE, SATELLITE;

    @Override

    public String toString() {
        switch (this) {
            case SHUTTLE: return "Shuttle";
            case ROVER: return "Rover";
            case LANDER: return "Lander";
            case PROBE: return "Probe";
            case SATELLITE: return "Satellite";
            default: return "";
        }
    }
}

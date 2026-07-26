package be.kdg.prog5.domain;

public enum CrewRole { COMMANDER, PILOT, MISSION_SPECIALIST, FLIGHT_ENGINEER, SCIENCE_OFFICER;

    @Override
    public String toString() {
        switch (this) {
            case COMMANDER: return "Commander";
            case PILOT: return "Pilot";
            case MISSION_SPECIALIST: return "Mission Specialist";
            case FLIGHT_ENGINEER: return "Flight Engineer";
            case SCIENCE_OFFICER: return "Science Officer";
            default: return "";
        }
    }
}

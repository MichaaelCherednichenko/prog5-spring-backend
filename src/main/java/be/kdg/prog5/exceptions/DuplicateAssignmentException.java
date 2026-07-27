package be.kdg.prog5.exceptions;

public class DuplicateAssignmentException extends RuntimeException {
    public DuplicateAssignmentException(int missionId, int astronautId) {
        super("Astronaut " + astronautId + " is already assigned to mission " + missionId + ".");
    }
}

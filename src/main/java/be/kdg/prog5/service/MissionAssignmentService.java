package be.kdg.prog5.service;

import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.domain.ApplicationUser;
import be.kdg.prog5.domain.CrewRole;
import be.kdg.prog5.domain.Mission;
import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.exceptions.DuplicateAssignmentException;
import be.kdg.prog5.exceptions.ResourceNotFoundException;
import be.kdg.prog5.repository.AstronautRepository;
import be.kdg.prog5.repository.ApplicationUserRepository;
import be.kdg.prog5.repository.MissionAssignmentRepository;
import be.kdg.prog5.repository.MissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MissionAssignmentService {
    private final MissionRepository missionRepository;
    private final AstronautRepository astronautRepository;
    private final MissionAssignmentRepository assignmentRepository;
    private final ApplicationUserService applicationUserService;

    public MissionAssignmentService(
            MissionRepository missionRepository,
            AstronautRepository astronautRepository,
            MissionAssignmentRepository assignmentRepository,
            ApplicationUserRepository applicationUserRepository, ApplicationUserService applicationUserService) {
        this.missionRepository = missionRepository;
        this.astronautRepository = astronautRepository;
        this.assignmentRepository = assignmentRepository;
        this.applicationUserService = applicationUserService;
    }

    public List<MissionAssignment> findAll() {
        return assignmentRepository.findAll();
    }

    public List<MissionAssignment> getAssignmentsForMission(int missionId) {
        Mission mission = missionRepository.findByIdWithAssignments(missionId)
                .orElseThrow(() -> new ResourceNotFoundException("Mission", missionId));

        return mission.getAssignments().stream()
                .sorted((first, second) -> Integer.compare(
                        first.getCrewPosition(), second.getCrewPosition()))
                .toList();
    }

    @Transactional
    public MissionAssignment addAssignment(
            int missionId, int astronautId, CrewRole role, int crewPosition, String username) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new ResourceNotFoundException("Mission", missionId));
        Astronaut astronaut = astronautRepository.findById(astronautId)
                .orElseThrow(() -> new ResourceNotFoundException("Astronaut", astronautId));
        ApplicationUser owner = applicationUserService.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Authenticated user was not found"));

        if (assignmentRepository.existsByMissionIdAndAstronautId(missionId, astronautId)) {
            throw new DuplicateAssignmentException(missionId, astronautId);
        }

        return assignmentRepository.save(
                new MissionAssignment(mission, astronaut, role, crewPosition, owner));
    }

    @Transactional
    public MissionAssignment updateAssignment(
            int missionId, int assignmentId, CrewRole role, Integer crewPosition) {
        MissionAssignment assignment = assignmentRepository.findByIdAndMissionId(assignmentId, missionId)
                .orElseThrow(() -> new ResourceNotFoundException("Mission assignment", assignmentId));

        if (role != null) {
            assignment.changeRole(role);
        }

        if (crewPosition != null) {
            assignment.changeCrewPosition(crewPosition);
        }

        return assignment;
    }

    @Transactional
    public void deleteAssignment(int missionId, int assignmentId) {
        MissionAssignment assignment = assignmentRepository.findByIdAndMissionId(assignmentId, missionId)
                .orElseThrow(() -> new ResourceNotFoundException("Mission assignment", assignmentId));

        assignmentRepository.delete(assignment);
    }

    public boolean isAssignmentOwner(int assignmentId, String username) {
        return assignmentRepository.existsByIdAndOwnerUsername(
                assignmentId, username);
    }
}

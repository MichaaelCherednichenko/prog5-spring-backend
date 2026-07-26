package be.kdg.prog5.service;

import be.kdg.prog5.domain.*;
import be.kdg.prog5.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class MissionService {
    private final MissionRepository missionRepository;
    private final AstronautRepository astronautRepository;
    private final MissionAssignmentRepository assignmentRepository;
    private final SpacecraftRepository spacecraftRepository;

    public MissionService(MissionRepository missionRepository, AstronautRepository astronautRepository,
                          MissionAssignmentRepository assignmentRepository, SpacecraftRepository spacecraftRepository) {
        this.missionRepository = missionRepository;
        this.astronautRepository = astronautRepository;
        this.assignmentRepository = assignmentRepository;
        this.spacecraftRepository = spacecraftRepository;
    }

    public List<Mission> getMissions() {
        return missionRepository.findAll();
    }

    public List<Mission> filterMissions(MissionType type) {
        return missionRepository.findByMissionType(type);
    }

    public Mission getMissionByIdWithAstronautsAndSpacecraftMissions(int id) {
        return missionRepository.findByIdWithDetails(id).orElseThrow();
    }

    public Optional<List<MissionAssignment>> getAssignmentsForMission(int missionId) {
        return missionRepository.findByIdWithAssignments(missionId)
                .map(mission -> mission.getAssignments().stream()
                        .sorted((first, second) -> Integer.compare(first.getCrewPosition(), second.getCrewPosition()))
                        .toList());
    }

    @Transactional
    public boolean deleteAssignment(int missionId, int assignmentId) {
        Optional<MissionAssignment> assignment = assignmentRepository.findByIdAndMissionId(assignmentId, missionId);

        if (assignment.isEmpty()) {
            return false;
        }

        assignmentRepository.delete(assignment.get());
        return true;
    }

    @Transactional
    public void insertFormMission(Mission mission, Astronaut astronaut) {
        if (astronaut.getId() == 0) astronautRepository.save(astronaut);
        missionRepository.save(mission);
        assignmentRepository.save(new MissionAssignment(mission, astronaut, CrewRole.MISSION_SPECIALIST, 1));
    }

    @Transactional
    public void deleteMissionById(int id) {
        assignmentRepository.deleteByMissionId(id);
        missionRepository.deleteById(id);
    }

    @Transactional
    public void deleteSpacecraftById(int id) {
        Spacecraft spacecraft = spacecraftRepository.findByIdWithMissions(id).orElseThrow();
        spacecraft.getMissions().forEach(mission -> mission.setSpacecraft(null));
        spacecraftRepository.delete(spacecraft);
    }
}

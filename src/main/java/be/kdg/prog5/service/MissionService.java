package be.kdg.prog5.service;

import be.kdg.prog5.domain.*;
import be.kdg.prog5.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MissionService {
    private final MissionRepository missionRepository;
    private final AstronautRepository astronautRepository;
    private final MissionAssignmentRepository assignmentRepository;
    private final SpacecraftRepository spacecraftRepository;
    private final ApplicationUserRepository applicationUserRepository;

    public MissionService(MissionRepository missionRepository, AstronautRepository astronautRepository,
                          MissionAssignmentRepository assignmentRepository, SpacecraftRepository spacecraftRepository,
                          ApplicationUserRepository applicationUserRepository) {
        this.missionRepository = missionRepository;
        this.astronautRepository = astronautRepository;
        this.assignmentRepository = assignmentRepository;
        this.spacecraftRepository = spacecraftRepository;
        this.applicationUserRepository = applicationUserRepository;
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

    @Transactional
    public void insertFormMission(Mission mission, Astronaut astronaut, String username) {
        if (astronaut.getId() == 0) astronautRepository.save(astronaut);
        missionRepository.save(mission);
        ApplicationUser owner = applicationUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Authenticated user was not found"));
        assignmentRepository.save(
                new MissionAssignment(mission, astronaut, CrewRole.MISSION_SPECIALIST, 1, owner));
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


    public boolean isAstronautChoiceValid(
            Integer astronautId,
            String fullName,
            LocalDate birthDate
    ) {
        if (astronautId != null) {
            return true;
        }

        return fullName != null
                && !fullName.isBlank()
                && birthDate != null;
    }
}

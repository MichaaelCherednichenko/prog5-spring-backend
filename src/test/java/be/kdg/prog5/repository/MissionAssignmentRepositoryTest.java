package be.kdg.prog5.repository;

import be.kdg.prog5.domain.ApplicationUser;
import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.domain.AstronautSpecialization;
import be.kdg.prog5.domain.CrewRole;
import be.kdg.prog5.domain.Mission;
import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.domain.MissionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class MissionAssignmentRepositoryTest {
    @Autowired
    private MissionAssignmentRepository assignmentRepository;
    @Autowired
    private MissionRepository missionRepository;
    @Autowired
    private AstronautRepository astronautRepository;
    @Autowired
    private ApplicationUserRepository userRepository;

    private Mission mission;
    private Astronaut astronaut;
    private ApplicationUser owner;
    private MissionAssignment assignment;

    @BeforeEach
    void setUp() {
        assignmentRepository.deleteAll();
        missionRepository.deleteAll();
        astronautRepository.deleteAll();
        userRepository.deleteAll();

        owner = userRepository.save(new ApplicationUser("repository-owner", "encoded-password", false));
        mission = missionRepository.save(new Mission(
                "Repository Mission", MissionType.ORBITAL, LocalDate.of(2035, 1, 10),
                12, 5000000, true, null));
        astronaut = astronautRepository.save(new Astronaut(
                "Repository Astronaut", LocalDate.of(1990, 5, 20), 2, 80_000,
                AstronautSpecialization.PILOT, true, null));
        assignment = assignmentRepository.saveAndFlush(new MissionAssignment(
                mission, astronaut, CrewRole.PILOT, 1, owner));
    }

    @Test
    void deletingAssignmentShouldKeepMissionAstronautAndOwner() {
        assignmentRepository.deleteById(assignment.getId());
        assignmentRepository.flush();

        assertFalse(assignmentRepository.existsById(assignment.getId()));
        assertTrue(missionRepository.existsById(mission.getId()));
        assertTrue(astronautRepository.existsById(astronaut.getId()));
        assertTrue(userRepository.existsById(owner.getId()));
    }

    @Test
    void assigningSameAstronautToSameMissionTwiceShouldViolateUniqueConstraint() {
        MissionAssignment duplicate = new MissionAssignment(
                mission, astronaut, CrewRole.COMMANDER, 2, owner);

        assertThrows(DataIntegrityViolationException.class,
                () -> assignmentRepository.saveAndFlush(duplicate));
    }
}
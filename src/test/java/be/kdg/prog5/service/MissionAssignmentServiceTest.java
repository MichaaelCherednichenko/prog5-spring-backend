package be.kdg.prog5.service;

import be.kdg.prog5.domain.ApplicationUser;
import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.domain.AstronautSpecialization;
import be.kdg.prog5.domain.CrewRole;
import be.kdg.prog5.domain.Mission;
import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.domain.MissionType;
import be.kdg.prog5.exceptions.DuplicateAssignmentException;
import be.kdg.prog5.exceptions.ResourceNotFoundException;
import be.kdg.prog5.repository.ApplicationUserRepository;
import be.kdg.prog5.repository.AstronautRepository;
import be.kdg.prog5.repository.MissionAssignmentRepository;
import be.kdg.prog5.repository.MissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class MissionAssignmentServiceTest {
    @Autowired
    private MissionAssignmentService assignmentService;
    @Autowired
    private MissionAssignmentRepository assignmentRepository;
    @Autowired
    private MissionRepository missionRepository;
    @Autowired
    private AstronautRepository astronautRepository;
    @Autowired
    private ApplicationUserRepository userRepository;

    private Mission mission;
    private Astronaut firstAstronaut;
    private Astronaut secondAstronaut;
    private Astronaut unassignedAstronaut;
    private ApplicationUser owner;

    @BeforeEach
    void setUp() {
        assignmentRepository.deleteAll();
        missionRepository.deleteAll();
        astronautRepository.deleteAll();
        userRepository.deleteAll();

        owner = userRepository.save(new ApplicationUser("service-owner", "encoded-password", false));
        mission = missionRepository.save(new Mission(
                "Service Mission", MissionType.LUNAR, LocalDate.of(2036, 2, 15),
                20, 8000000, true, null));
        firstAstronaut = astronautRepository.save(new Astronaut("First Astronaut", LocalDate.of(1992, 3, 12), 1, 75_000,
                AstronautSpecialization.ENGINEER, true, null));
        secondAstronaut = astronautRepository.save(new Astronaut("Second Astronaut", LocalDate.of(1992, 3, 12), 1, 75_000,
                AstronautSpecialization.ENGINEER, true, null));
        unassignedAstronaut = astronautRepository.save(new Astronaut("Unassigned Astronaut", LocalDate.of(1992, 3, 12), 1, 75_000,
                AstronautSpecialization.ENGINEER, true, null));

        assignmentRepository.saveAll(List.of(
                new MissionAssignment(mission, firstAstronaut, CrewRole.COMMANDER, 3, owner),
                new MissionAssignment(mission, secondAstronaut, CrewRole.PILOT, 1, owner)
        ));
    }

    @Test
    void getAssignmentsForMissionShouldSortByCrewPosition() {
        List<MissionAssignment> assignments = assignmentService.getAssignmentsForMission(mission.getId());

        assertEquals(List.of(1, 3), assignments.stream()
                .map(MissionAssignment::getCrewPosition)
                .toList());
    }

    @Test
    void getAssignmentsForMissingMissionShouldThrowResourceNotFoundException() {
        assertThrows(ResourceNotFoundException.class,
                () -> assignmentService.getAssignmentsForMission(999_999));
    }

    @Test
    void addAssignmentShouldPersistAssignmentWithAuthenticatedOwner() {
        MissionAssignment created = assignmentService.addAssignment(
                mission.getId(), unassignedAstronaut.getId(), CrewRole.SCIENCE_OFFICER,
                2, owner.getUsername());

        assertTrue(created.getId() > 0);
        assertEquals(owner.getUsername(), created.getOwner().getUsername());
        assertEquals(3, assignmentRepository.count());
    }

    @Test
    void addDuplicateAssignmentShouldThrowDuplicateAssignmentException() {
        assertThrows(DuplicateAssignmentException.class, () -> assignmentService.addAssignment(
                mission.getId(), firstAstronaut.getId(), CrewRole.PILOT,
                2, owner.getUsername()));
    }

    @Test
    void addAssignmentWithMissingAstronautShouldThrowResourceNotFoundException() {
        assertThrows(ResourceNotFoundException.class, () -> assignmentService.addAssignment(
                mission.getId(), 999_999, CrewRole.PILOT,
                2, owner.getUsername()));
    }
}
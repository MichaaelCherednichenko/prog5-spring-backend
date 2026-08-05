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
import be.kdg.prog5.repository.AstronautRepository;
import be.kdg.prog5.repository.MissionAssignmentRepository;
import be.kdg.prog5.repository.MissionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = MissionAssignmentService.class)
class MissionAssignmentServiceUnitTest {
    @Autowired
    private MissionAssignmentService assignmentService;

    @MockitoBean
    private MissionRepository missionRepository;
    @MockitoBean
    private AstronautRepository astronautRepository;
    @MockitoBean
    private MissionAssignmentRepository assignmentRepository;
    @MockitoBean
    private ApplicationUserService applicationUserService;

    @Test
    void addAssignmentShouldCreateOwnedAssignment() {
        var mission = newMission();
        var astronaut = newAstronaut();
        var owner = new ApplicationUser("peasant", "encoded-password", false);
        given(missionRepository.findById(3)).willReturn(Optional.of(mission));
        given(astronautRepository.findById(7)).willReturn(Optional.of(astronaut));
        given(applicationUserService.findByUsername("peasant")).willReturn(Optional.of(owner));
        given(assignmentRepository.existsByMissionIdAndAstronautId(3, 7)).willReturn(false);
        given(assignmentRepository.save(any(MissionAssignment.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        var result = assignmentService.addAssignment(
                3, 7, CrewRole.PILOT, 2, "peasant");

        var assignmentCaptor = ArgumentCaptor.forClass(MissionAssignment.class);
        verify(assignmentRepository).save(assignmentCaptor.capture());
        var savedAssignment = assignmentCaptor.getValue();
        assertSame(savedAssignment, result);
        assertSame(mission, savedAssignment.getMission());
        assertSame(astronaut, savedAssignment.getAstronaut());
        assertSame(owner, savedAssignment.getOwner());
        assertEquals(CrewRole.PILOT, savedAssignment.getRole());
        assertEquals(2, savedAssignment.getCrewPosition());
        verify(assignmentRepository).existsByMissionIdAndAstronautId(3, 7);
    }

    @Test
    void addAssignmentShouldFailWhenMissionDoesNotExist() {
        given(missionRepository.findById(999)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                assignmentService.addAssignment(999, 7, CrewRole.PILOT, 2, "peasant"));

        verifyNoInteractions(astronautRepository, assignmentRepository, applicationUserService);
    }

    @Test
    void addAssignmentShouldFailWhenAstronautDoesNotExist() {
        given(missionRepository.findById(3)).willReturn(Optional.of(newMission()));
        given(astronautRepository.findById(999)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                assignmentService.addAssignment(3, 999, CrewRole.PILOT, 2, "peasant"));

        verifyNoInteractions(assignmentRepository, applicationUserService);
    }

    @Test
    void addAssignmentShouldFailWhenAuthenticatedUserDoesNotExist() {
        given(missionRepository.findById(3)).willReturn(Optional.of(newMission()));
        given(astronautRepository.findById(7)).willReturn(Optional.of(newAstronaut()));
        given(applicationUserService.findByUsername("missing-user")).willReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                assignmentService.addAssignment(3, 7, CrewRole.PILOT, 2, "missing-user"));

        verifyNoInteractions(assignmentRepository);
    }

    @Test
    void addAssignmentShouldFailWhenAstronautIsAlreadyAssigned() {
        given(missionRepository.findById(3)).willReturn(Optional.of(newMission()));
        given(astronautRepository.findById(7)).willReturn(Optional.of(newAstronaut()));
        given(applicationUserService.findByUsername("peasant"))
                .willReturn(Optional.of(new ApplicationUser("peasant", "encoded-password", false)));
        given(assignmentRepository.existsByMissionIdAndAstronautId(3, 7)).willReturn(true);

        assertThrows(DuplicateAssignmentException.class, () ->
                assignmentService.addAssignment(3, 7, CrewRole.PILOT, 2, "peasant"));

        verify(assignmentRepository, never()).save(any());
    }

    @Test
    void updateAssignmentShouldChangeRoleAndCrewPosition() {
        var assignment = newAssignment(CrewRole.COMMANDER, 1);
        given(assignmentRepository.findByIdAndMissionId(12, 3))
                .willReturn(Optional.of(assignment));

        var result = assignmentService.updateAssignment(3, 12, CrewRole.PILOT, 2);

        assertSame(assignment, result);
        assertEquals(CrewRole.PILOT, result.getRole());
        assertEquals(2, result.getCrewPosition());
        verify(assignmentRepository).findByIdAndMissionId(12, 3);
    }

    @Test
    void updateAssignmentShouldOnlyChangeRoleWhenPositionIsNull() {
        var assignment = newAssignment(CrewRole.COMMANDER, 1);
        given(assignmentRepository.findByIdAndMissionId(12, 3))
                .willReturn(Optional.of(assignment));

        var result = assignmentService.updateAssignment(3, 12, CrewRole.PILOT, null);

        assertEquals(CrewRole.PILOT, result.getRole());
        assertEquals(1, result.getCrewPosition());
    }

    @Test
    void updateAssignmentShouldOnlyChangePositionWhenRoleIsNull() {
        var assignment = newAssignment(CrewRole.COMMANDER, 1);
        given(assignmentRepository.findByIdAndMissionId(12, 3))
                .willReturn(Optional.of(assignment));

        var result = assignmentService.updateAssignment(3, 12, null, 4);

        assertEquals(CrewRole.COMMANDER, result.getRole());
        assertEquals(4, result.getCrewPosition());
    }

    @Test
    void updateAssignmentShouldFailWhenAssignmentDoesNotBelongToMission() {
        given(assignmentRepository.findByIdAndMissionId(12, 3)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                assignmentService.updateAssignment(3, 12, CrewRole.PILOT, 2));
    }

    private MissionAssignment newAssignment(CrewRole role, int crewPosition) {
        return new MissionAssignment(newMission(), newAstronaut(), role, crewPosition,
                new ApplicationUser("peasant", "encoded-password", false));
    }

    private Mission newMission() {
        return new Mission("Unit Test Mission", MissionType.LUNAR,
                LocalDate.of(2035, 1, 1), 10, 1_000_000, true, null);
    }

    private Astronaut newAstronaut() {
        return new Astronaut("Unit Test Astronaut", LocalDate.of(1990, 1, 1),
                2, 80_000, AstronautSpecialization.PILOT, true, null);
    }
}

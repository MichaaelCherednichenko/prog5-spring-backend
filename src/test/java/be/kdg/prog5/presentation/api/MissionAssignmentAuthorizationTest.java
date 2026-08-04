package be.kdg.prog5.presentation.api;

import be.kdg.prog5.domain.ApplicationUser;
import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.domain.AstronautSpecialization;
import be.kdg.prog5.domain.CrewRole;
import be.kdg.prog5.domain.Mission;
import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.domain.MissionType;
import be.kdg.prog5.presentation.api.dto.NewMissionAssignmentDto;
import be.kdg.prog5.presentation.api.dto.UpdateMissionAssignmentDto;
import be.kdg.prog5.repository.ApplicationUserRepository;
import be.kdg.prog5.repository.AstronautRepository;
import be.kdg.prog5.repository.MissionAssignmentRepository;
import be.kdg.prog5.repository.MissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MissionAssignmentAuthorizationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MissionAssignmentRepository assignmentRepository;
    @Autowired
    private MissionRepository missionRepository;
    @Autowired
    private AstronautRepository astronautRepository;
    @Autowired
    private ApplicationUserRepository userRepository;

    private Mission mission;
    private MissionAssignment assignment;

    @BeforeEach
    void setUp() {
        assignmentRepository.deleteAll();
        missionRepository.deleteAll();
        astronautRepository.deleteAll();
        userRepository.deleteAll();

        ApplicationUser owner = userRepository.save(
                new ApplicationUser("assignment-owner", "encoded-password", false));
        userRepository.save(new ApplicationUser("other-user", "encoded-password", false));
        userRepository.save(new ApplicationUser("administrator", "encoded-password", true));

        mission = missionRepository.save(new Mission(
                "Authorization Mission", MissionType.LUNAR, LocalDate.of(2039, 7, 16),
                8, 15000000, true, null));
        Astronaut astronaut = astronautRepository.save(new Astronaut(
                "Authorization Astronaut", LocalDate.of(1989, 8, 5), 3, 90000,
                AstronautSpecialization.PILOT, true, null));
        assignment = assignmentRepository.save(new MissionAssignment(
                mission, astronaut, CrewRole.COMMANDER, 1, owner));
    }

    @Test
    void ownerShouldBeAllowedToUpdateAssignment() throws Exception {
        var assignmentDto = new UpdateMissionAssignmentDto(CrewRole.PILOT, 2);

        mockMvc.perform(patch("/api/missions/{missionId}/assignments/{assignmentId}",
                mission.getId(), assignment.getId())
                .with(user("assignment-owner").roles("USER"))
                .with(csrf())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.valueOf("application/merge-patch+json"))
                .content(objectMapper.writeValueAsString(assignmentDto))).andExpect(status().isOk());
    }

    @Test
    void otherUserShouldNotBeAllowedToUpdateAssignment() throws Exception {
        var assignmentDto = new UpdateMissionAssignmentDto(CrewRole.PILOT, 2);

        mockMvc.perform(patch("/api/missions/{missionId}/assignments/{assignmentId}",
                mission.getId(), assignment.getId())
                .with(user("other-user").roles("USER"))
                .with(csrf())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.valueOf("application/merge-patch+json"))
                .content(objectMapper.writeValueAsString(assignmentDto))).andExpect(status().isForbidden());
    }

    @Test
    void anonymousUserShouldNotBeAllowedToUpdateAssignment() throws Exception {
        var assignmentDto = new UpdateMissionAssignmentDto(CrewRole.PILOT, 2);

        mockMvc.perform(patch("/api/missions/{missionId}/assignments/{assignmentId}",
                mission.getId(), assignment.getId())
                .with(csrf())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.valueOf("application/merge-patch+json"))
                .content(objectMapper.writeValueAsString(assignmentDto))).andExpect(status().isForbidden());
    }

    @Test
    void administratorShouldBeAllowedToUpdateAssignment() throws Exception {
        var assignmentDto = new UpdateMissionAssignmentDto(CrewRole.PILOT, 2);

        mockMvc.perform(patch("/api/missions/{missionId}/assignments/{assignmentId}",
                mission.getId(), assignment.getId())
                .with(user("administrator").roles("ADMIN"))
                .with(csrf())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.valueOf("application/merge-patch+json"))
                .content(objectMapper.writeValueAsString(assignmentDto))).andExpect(status().isOk());
    }

    @Test
    void ownerShouldBeAllowedToDeleteAssignment() throws Exception {
        mockMvc.perform(delete("/api/missions/{missionId}/assignments/{assignmentId}",
                mission.getId(), assignment.getId())
                .with(user("assignment-owner").roles("USER"))
                .with(csrf())
                .accept(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());
    }

    @Test
    void otherUserShouldNotBeAllowedToDeleteAssignment() throws Exception {
        mockMvc.perform(delete("/api/missions/{missionId}/assignments/{assignmentId}",
                mission.getId(), assignment.getId())
                .with(user("other-user").roles("USER"))
                .with(csrf())
                .accept(MediaType.APPLICATION_JSON)).andExpect(status().isForbidden());
    }

    @Test
    void anonymousUserShouldNotBeAllowedToDeleteAssignment() throws Exception {
        mockMvc.perform(delete("/api/missions/{missionId}/assignments/{assignmentId}",
                mission.getId(), assignment.getId())
                .with(csrf())
                .accept(MediaType.APPLICATION_JSON)).andExpect(status().isForbidden());
    }

    @Test
    void administratorShouldBeAllowedToDeleteAssignment() throws Exception {
        mockMvc.perform(delete("/api/missions/{missionId}/assignments/{assignmentId}",
                mission.getId(), assignment.getId())
                .with(user("administrator").roles("ADMIN"))
                .with(csrf())
                .accept(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());
    }
}
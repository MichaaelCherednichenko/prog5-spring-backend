package be.kdg.prog5.presentation.api;

import be.kdg.prog5.domain.ApplicationUser;
import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.domain.AstronautSpecialization;
import be.kdg.prog5.domain.CrewRole;
import be.kdg.prog5.domain.Mission;
import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.domain.MissionType;
import be.kdg.prog5.presentation.api.dto.NewMissionAssignmentDto;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MissionRestControllerTest {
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
    private Astronaut assignedAstronaut;
    private Astronaut unassignedAstronaut;
    private ApplicationUser apiUser;

    @BeforeEach
    void setUp() {
        assignmentRepository.deleteAll();
        missionRepository.deleteAll();
        astronautRepository.deleteAll();
        userRepository.deleteAll();

        apiUser = userRepository.save(new ApplicationUser("api-user", "encoded-password", false));
        mission = missionRepository.save(new Mission(
                "API Mission", MissionType.MARS, LocalDate.of(2038, 4, 12),
                40, 12000000, true, null));
        assignedAstronaut = astronautRepository.save(new Astronaut("Assigned Astronaut", LocalDate.of(1991,
                        6, 20), 1, 82000, AstronautSpecialization.ENGINEER,
                        true, null));
        unassignedAstronaut = astronautRepository.save(new Astronaut("Unassigned Astronaut", LocalDate.of(1991,
                6, 20), 1, 82000, AstronautSpecialization.ENGINEER,
                true, null));

        assignmentRepository.save(new MissionAssignment(
                mission, assignedAstronaut, CrewRole.COMMANDER, 1, apiUser));
    }

    @Test
    void getAssignmentsShouldReturnMissionAssignmentsAsJson() throws Exception {
        mockMvc.perform(get("/api/missions/{missionId}/assignments", mission.getId())
                        .with(user("api-user").roles("USER"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].astronautName").value("Assigned Astronaut"))
                .andExpect(jsonPath("$[0].ownerUsername").value("api-user"));
    }

    @Test
    void getAssignmentsForMissingMissionShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/missions/{missionId}/assignments", 999999)
                        .with(user("api-user").roles("USER"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void postAssignmentShouldCreateAssignmentOwnedByAuthenticatedUser() throws Exception {
        var assignmentDto = new NewMissionAssignmentDto(
                unassignedAstronaut.getId(), CrewRole.SCIENCE_OFFICER, 2);

        mockMvc.perform(post("/api/missions/{missionId}/assignments", mission.getId())
                        .with(user("api-user").roles("USER"))
                        .with(csrf())
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assignmentDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.astronautName").value("Unassigned Astronaut"))
                .andExpect(jsonPath("$.ownerUsername").value("api-user"));
    }

    @Test
    void postDuplicateAssignmentShouldReturnConflict() throws Exception {
        var assignmentDto = new NewMissionAssignmentDto(
                assignedAstronaut.getId(), CrewRole.PILOT, 2);

        mockMvc.perform(post("/api/missions/{missionId}/assignments", mission.getId())
                        .with(user("api-user").roles("USER"))
                        .with(csrf())
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assignmentDto)))
                .andExpect(status().isConflict());
    }
}

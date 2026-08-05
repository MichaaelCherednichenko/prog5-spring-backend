package be.kdg.prog5.presentation.api;

import be.kdg.prog5.domain.CrewRole;
import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.exceptions.DuplicateAssignmentException;
import be.kdg.prog5.exceptions.ResourceNotFoundException;
import be.kdg.prog5.presentation.api.dto.MissionAssignmentDto;
import be.kdg.prog5.presentation.api.dto.NewMissionAssignmentDto;
import be.kdg.prog5.presentation.api.mapper.MissionAssignmentMapper;
import be.kdg.prog5.security.SecurityConfig;
import be.kdg.prog5.service.MissionAssignmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MissionRestController.class)
@Import(SecurityConfig.class)
class MissionRestControllerUnitTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MissionAssignmentService assignmentService;
    @MockitoBean
    private MissionAssignmentMapper assignmentMapper;

    @Test
    void addAssignmentShouldReturnCreatedAssignment() throws Exception {
        var requestDto = new NewMissionAssignmentDto(7, CrewRole.PILOT, 2);
        var assignment = org.mockito.Mockito.mock(MissionAssignment.class);
        var responseDto = new MissionAssignmentDto(
                12, 7, "Buzz Aldrin", CrewRole.PILOT, 2, "peasant");
        given(assignmentService.addAssignment(3, 7, CrewRole.PILOT, 2, "peasant"))
                .willReturn(assignment);
        given(assignmentMapper.toMissionAssignmentDto(assignment)).willReturn(responseDto);

        mockMvc.perform(post("/api/missions/{missionId}/assignments", 3)
                        .with(user("peasant").roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.astronautName").value("Buzz Aldrin"))
                .andExpect(jsonPath("$.ownerUsername").value("peasant"));

        verify(assignmentService).addAssignment(3, 7, CrewRole.PILOT, 2, "peasant");
        verify(assignmentMapper).toMissionAssignmentDto(assignment);
    }

    @Test
    void addAssignmentShouldReturnBadRequestForInvalidInput() throws Exception {
        var invalidDto = new NewMissionAssignmentDto(null, null, 0);

        mockMvc.perform(post("/api/missions/{missionId}/assignments", 3)
                        .with(user("peasant").roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());

        verify(assignmentService, never()).addAssignment(any(Integer.class), any(Integer.class),
                any(CrewRole.class), any(Integer.class), any(String.class));
    }

    @Test
    void addAssignmentShouldReturnNotFoundWhenMissionDoesNotExist() throws Exception {
        var requestDto = new NewMissionAssignmentDto(7, CrewRole.PILOT, 2);
        given(assignmentService.addAssignment(999, 7, CrewRole.PILOT, 2, "peasant"))
                .willThrow(new ResourceNotFoundException("Mission", 999));

        mockMvc.perform(post("/api/missions/{missionId}/assignments", 999)
                        .with(user("peasant").roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound());

        verify(assignmentMapper, never()).toMissionAssignmentDto(any());
    }

    @Test
    void addAssignmentShouldReturnConflictForDuplicateAssignment() throws Exception {
        var requestDto = new NewMissionAssignmentDto(7, CrewRole.PILOT, 2);
        given(assignmentService.addAssignment(3, 7, CrewRole.PILOT, 2, "peasant"))
                .willThrow(new DuplicateAssignmentException(3, 7));

        mockMvc.perform(post("/api/missions/{missionId}/assignments", 3)
                        .with(user("peasant").roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isConflict());

        verify(assignmentMapper, never()).toMissionAssignmentDto(any());
    }

    @Test
    void addAssignmentShouldReturnForbiddenForAnonymousUser() throws Exception {
        var requestDto = new NewMissionAssignmentDto(7, CrewRole.PILOT, 2);

        mockMvc.perform(post("/api/missions/{missionId}/assignments", 3)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isForbidden());

        verify(assignmentService, never()).addAssignment(any(Integer.class), any(Integer.class),
                any(CrewRole.class), any(Integer.class), any(String.class));
    }
}

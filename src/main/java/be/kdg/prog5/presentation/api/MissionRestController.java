package be.kdg.prog5.presentation.api;

import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.presentation.api.dto.MissionAssignmentDto;
import be.kdg.prog5.presentation.api.dto.NewMissionAssignmentDto;
import be.kdg.prog5.presentation.api.dto.UpdateMissionAssignmentDto;
import be.kdg.prog5.presentation.api.mapper.MissionAssignmentMapper;
import be.kdg.prog5.security.annotations.AssignmentOwnerOrAdmin;
import be.kdg.prog5.service.MissionAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
public class MissionRestController {
    private final MissionAssignmentService assignmentService;
    private final MissionAssignmentMapper assignmentMapper;

    public MissionRestController(
            MissionAssignmentService assignmentService,
            MissionAssignmentMapper assignmentMapper) {
        this.assignmentService = assignmentService;
        this.assignmentMapper = assignmentMapper;
    }

    @GetMapping(value = "/{missionId}/assignments", produces = "application/json")
    public ResponseEntity<List<MissionAssignmentDto>> getAssignments(@PathVariable int missionId) {
        return ResponseEntity.ok(assignmentMapper.toMissionAssignmentDtoList(
                assignmentService.getAssignmentsForMission(missionId)));
    }

    @PostMapping(value = "/{missionId}/assignments",
            consumes = "application/json", produces = "application/json")
    public ResponseEntity<MissionAssignmentDto> addAssignment(
            @PathVariable int missionId,
            @RequestBody @Valid NewMissionAssignmentDto assignmentDto,
            @AuthenticationPrincipal UserDetails userDetails) {
        MissionAssignment assignment = assignmentService.addAssignment(
                missionId,
                assignmentDto.astronautId(),
                assignmentDto.role(),
                assignmentDto.crewPosition(),
                userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentMapper.toMissionAssignmentDto(assignment));
    }

    @PatchMapping(value = "/{missionId}/assignments/{assignmentId}",
            consumes = "application/merge-patch+json", produces = "application/json")
    @AssignmentOwnerOrAdmin
    public ResponseEntity<MissionAssignmentDto> updateAssignment(
            @PathVariable int missionId,
            @PathVariable int assignmentId,
            @RequestBody @Valid UpdateMissionAssignmentDto assignmentDto,
            @AuthenticationPrincipal UserDetails userDetails) {
        MissionAssignment assignment = assignmentService.updateAssignment(
                        missionId,
                        assignmentId,
                        assignmentDto.role(),
                        assignmentDto.crewPosition());

        return ResponseEntity.ok(assignmentMapper.toMissionAssignmentDto(assignment));
    }

    @DeleteMapping("/{missionId}/assignments/{assignmentId}")
    @AssignmentOwnerOrAdmin
    public ResponseEntity<Void> deleteAssignment(
            @PathVariable int missionId,
            @PathVariable int assignmentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        assignmentService.deleteAssignment(missionId, assignmentId);
        return ResponseEntity.noContent().build();
    }
}

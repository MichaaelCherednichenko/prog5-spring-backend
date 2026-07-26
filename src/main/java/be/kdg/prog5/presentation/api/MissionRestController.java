package be.kdg.prog5.presentation.api;

import be.kdg.prog5.presentation.api.dto.MissionAssignmentDto;
import be.kdg.prog5.presentation.api.mapper.MissionAssignmentMapper;
import be.kdg.prog5.service.MissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
public class MissionRestController {
    private final MissionService missionService;
    private final MissionAssignmentMapper assignmentMapper;

    public MissionRestController(MissionService missionService, MissionAssignmentMapper assignmentMapper) {
        this.missionService = missionService;
        this.assignmentMapper = assignmentMapper;
    }

    @GetMapping(value = "/{missionId}/assignments", produces = "application/json")
    public ResponseEntity<List<MissionAssignmentDto>> getAssignments(@PathVariable int missionId) {
        return missionService.getAssignmentsForMission(missionId)
                .map(assignments -> ResponseEntity.ok(
                        assignmentMapper.toMissionAssignmentDtoList(assignments)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{missionId}/assignments/{assignmentId}")
    public ResponseEntity<Void> deleteAssignment(
            @PathVariable int missionId,
            @PathVariable int assignmentId) {
        if (!missionService.deleteAssignment(missionId, assignmentId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}

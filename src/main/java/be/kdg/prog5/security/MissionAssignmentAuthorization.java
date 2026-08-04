package be.kdg.prog5.security;

import be.kdg.prog5.service.MissionAssignmentService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class MissionAssignmentAuthorization {
    private final MissionAssignmentService assignmentService;

    public MissionAssignmentAuthorization(MissionAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    public boolean canManage(int assignmentId, UserDetails userDetails) {
        if (userDetails == null) {
            return false;
        }

        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        return isAdmin || assignmentService.isAssignmentOwner(
                assignmentId, userDetails.getUsername());
    }
}

package be.kdg.prog5.security;

import be.kdg.prog5.service.MissionAssignmentService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class MissionAssignmentAuthorization {
    private final MissionAssignmentService assignmentService;

    public MissionAssignmentAuthorization(MissionAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    public boolean canManage(int assignmentId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        return isAdmin || assignmentService.isAssignmentOwner(
                assignmentId, authentication.getName());
    }
}

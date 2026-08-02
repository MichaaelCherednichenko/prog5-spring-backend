package be.kdg.prog5.security.annotations;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("@missionAssignmentAuthorization.canManage(#assignmentId, authentication)")
public @interface AssignmentOwnerOrAdmin {
}

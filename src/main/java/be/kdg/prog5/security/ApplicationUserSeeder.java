package be.kdg.prog5.security;

import be.kdg.prog5.domain.ApplicationUser;
import be.kdg.prog5.domain.MissionAssignment;
import be.kdg.prog5.service.ApplicationUserService;
import be.kdg.prog5.service.MissionAssignmentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Profile("!test")
public class ApplicationUserSeeder implements CommandLineRunner {
    private final ApplicationUserService applicationUserService;
    private final PasswordEncoder passwordEncoder;
    private final MissionAssignmentService assignmentService;

    public ApplicationUserSeeder(
            ApplicationUserService applicationUserService,
            PasswordEncoder passwordEncoder,
            MissionAssignmentService assignmentService) {
        this.applicationUserService = applicationUserService;
        this.passwordEncoder = passwordEncoder;
        this.assignmentService = assignmentService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        ApplicationUser king = applicationUserService.addUser(new ApplicationUser(
                "KingOfThisApplication", passwordEncoder.encode("yesking"), true));
        ApplicationUser peasant = applicationUserService.addUser(new ApplicationUser(
                "MerePeasant", passwordEncoder.encode("iamworthnothing"), false));

        List<MissionAssignment> assignments = assignmentService.findAll();
        for (int i = 0; i < assignments.size(); i++) {
            assignments.get(i).assignOwner(i % 2 == 0 ? peasant : king);
        }
    }
}

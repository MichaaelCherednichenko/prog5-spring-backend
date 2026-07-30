package be.kdg.prog5.security;

import be.kdg.prog5.domain.ApplicationUser;
import be.kdg.prog5.service.ApplicationUserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class ApplicationUserSeeder implements CommandLineRunner {
    private final ApplicationUserService applicationUserService;
    private final PasswordEncoder passwordEncoder;

    public ApplicationUserSeeder(ApplicationUserService applicationUserService, PasswordEncoder passwordEncoder) {
        this.applicationUserService = applicationUserService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        applicationUserService.addUser(new ApplicationUser(
                "KingOfThisApplication", passwordEncoder.encode("yesking")));
        applicationUserService.addUser(new ApplicationUser(
                "MerePeasant", passwordEncoder.encode("iamworthnothing")));
    }
}

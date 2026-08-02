package be.kdg.prog5.service;

import be.kdg.prog5.domain.ApplicationUser;
import be.kdg.prog5.repository.ApplicationUserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ApplicationUserService {
    private final ApplicationUserRepository applicationUserRepository;

    public ApplicationUserService(ApplicationUserRepository applicationUserRepository) {
        this.applicationUserRepository = applicationUserRepository;
    }

    public Optional<ApplicationUser> findByUsername(String username) {
        return applicationUserRepository.findByUsername(username);
    }

    public ApplicationUser addUser(ApplicationUser user) {
        return applicationUserRepository.save(user);
    }
}
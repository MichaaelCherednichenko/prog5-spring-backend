package be.kdg.prog5.service;

import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.repository.AstronautRepository;
import be.kdg.prog5.repository.MissionAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AstronautService {
    private final AstronautRepository repository;
    private final MissionAssignmentRepository assignmentRepository;

    public AstronautService(AstronautRepository repository, MissionAssignmentRepository assignmentRepository) {
        this.repository = repository;
        this.assignmentRepository = assignmentRepository;
    }

    public List<Astronaut> getAstronauts() { return repository.findAll(); }
    public Astronaut getAstronautById(int id) { return repository.findById(id).orElseThrow(); }
    public Astronaut getAstronautByIdWithMissions(int id) { return repository.findByIdWithMissions(id).orElseThrow(); }

    @Cacheable("astronautSearch")
    public List<Astronaut> filterAstronauts(String name, LocalDate birthDate) {
        boolean hasName = name != null && !name.isBlank();
        if (hasName && birthDate != null) return repository.findByFullNameContainingIgnoreCaseAndBirthDate(name, birthDate);
        if (hasName) return repository.findByFullNameContainingIgnoreCase(name);
        if (birthDate != null) return repository.findByBirthDate(birthDate);
        return repository.findAll();
    }

    @Transactional
    @CacheEvict(value = "astronautSearch", allEntries = true)
    public Astronaut addAstronaut(Astronaut astronaut) {
        return repository.save(astronaut);
    }

    @Transactional
    @CacheEvict(value = "astronautSearch", allEntries = true)
    public List<Astronaut> addAstronauts(List<Astronaut> astronauts) {
        return repository.saveAll(astronauts);
    }

    @Transactional
    @CacheEvict(value = "astronautSearch", allEntries = true)
    public void deleteAstronautById(int id) {
        assignmentRepository.deleteByAstronautId(id);
        repository.deleteById(id);
    }
}

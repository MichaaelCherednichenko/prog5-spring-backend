package be.kdg.prog5.repository;

import be.kdg.prog5.domain.Astronaut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AstronautRepository extends JpaRepository<Astronaut, Integer> {

    List<Astronaut> findByFullNameContainingIgnoreCaseAndBirthDate(String name, LocalDate birthDate);
    List<Astronaut> findByFullNameContainingIgnoreCase(String name);
    List<Astronaut> findByBirthDate(LocalDate birthDate);

    @Query("""
            select distinct a from Astronaut a
            left join fetch a.missionAssignments ma
            left join fetch ma.mission
            where a.id = :id
            """)
    Optional<Astronaut> findByIdWithMissions(int id);
}

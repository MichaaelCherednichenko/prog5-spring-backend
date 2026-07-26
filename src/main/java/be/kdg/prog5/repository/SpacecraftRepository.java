package be.kdg.prog5.repository;

import be.kdg.prog5.domain.Spacecraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SpacecraftRepository extends JpaRepository<Spacecraft, Integer> {

    @Query("select distinct s from Spacecraft s left join fetch s.missions where s.id = :id")
    Optional<Spacecraft> findByIdWithMissions(int id);
}

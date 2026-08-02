package be.kdg.prog5.repository;

import be.kdg.prog5.domain.Mission;
import be.kdg.prog5.domain.MissionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MissionRepository extends JpaRepository<Mission, Integer> {

    List<Mission> findByMissionType(MissionType missionType);

    @Query("""
            select distinct m from Mission m
            left join fetch m.spacecraft s
            left join fetch s.missions
            where m.id = :id
            """)
    Optional<Mission> findByIdWithDetails(int id);

    @Query("""
            select distinct m from Mission m
            left join fetch m.assignments ma
            left join fetch ma.astronaut
            left join fetch ma.owner
            where m.id = :id
            """)
    Optional<Mission> findByIdWithAssignments(int id);
}

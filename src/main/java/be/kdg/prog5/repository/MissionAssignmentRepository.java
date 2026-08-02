package be.kdg.prog5.repository;

import be.kdg.prog5.domain.MissionAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MissionAssignmentRepository extends JpaRepository<MissionAssignment, Integer> {

    void deleteByMissionId(int missionId);
    void deleteByAstronautId(int astronautId);

    @Query("""
            select assignment from MissionAssignment assignment
            join fetch assignment.astronaut
            join fetch assignment.owner
            where assignment.id = :id and assignment.mission.id = :missionId
            """)
    Optional<MissionAssignment> findByIdAndMissionId(int id, int missionId);

    boolean existsByMissionIdAndAstronautId(int missionId, int astronautId);

    boolean existsByIdAndOwnerUsername(int id, String username);
}

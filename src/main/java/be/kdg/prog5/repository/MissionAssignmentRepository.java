package be.kdg.prog5.repository;

import be.kdg.prog5.domain.MissionAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MissionAssignmentRepository extends JpaRepository<MissionAssignment, Integer> {

    void deleteByMissionId(int missionId);
    void deleteByAstronautId(int astronautId);

    Optional<MissionAssignment> findByIdAndMissionId(int id, int missionId);
}

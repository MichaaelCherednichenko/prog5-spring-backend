package be.kdg.prog5.repository;

import be.kdg.prog5.domain.MissionAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MissionAssignmentRepository extends JpaRepository<MissionAssignment, Integer> {

    void deleteByMissionId(int missionId);
    void deleteByAstronautId(int astronautId);
}

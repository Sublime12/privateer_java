package com.privateer.orchestration;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BuildRepository extends JpaRepository<Build, Integer> {
    Optional<Build> findTopByChallengeIdOrderByCreatedAtDesc(Integer challengeId);
    void deleteByChallengeId(Integer challengeId);
}

package com.privateer.orchestration;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OrchestrationRepository extends JpaRepository<Orchestration, Integer> {
    Optional<Orchestration> findByChallengeId(Integer challengeId);
    void deleteByChallengeId(Integer challengeId);
}

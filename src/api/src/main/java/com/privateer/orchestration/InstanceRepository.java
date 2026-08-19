package com.privateer.orchestration;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InstanceRepository extends JpaRepository<Instance, Integer> {
    Optional<Instance> findByChallengeIdAndUserId(Integer challengeId, Integer userId);
    List<Instance> findByChallengeId(Integer challengeId);
    void deleteByChallengeId(Integer challengeId);
}

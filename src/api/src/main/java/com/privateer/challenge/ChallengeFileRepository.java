package com.privateer.challenge;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChallengeFileRepository extends JpaRepository<ChallengeFile, Integer> {
    List<ChallengeFile> findByChallengeId(Integer challengeId);
}

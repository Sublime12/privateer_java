package com.privateer.submission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Integer> {

    Optional<Submission> findTopByUserIdAndChallengeIdOrderBySubmittedAtDesc(Integer userId, Integer challengeId);

    int countByUserIdAndChallengeId(Integer userId, Integer challengeId);

    List<Submission> findByUserIdAndHasSucceededTrue(Integer userId);

    List<Submission> findByUserIdOrderBySubmittedAtAsc(Integer userId);

    @Query("SELECT COUNT(s) FROM Submission s WHERE s.challengeId = :cid AND s.hasSucceeded = true")
    int countSolvesByChallengeId(@Param("cid") Integer challengeId);

    @Query("SELECT s.hasSucceeded, COUNT(s) FROM Submission s WHERE s.userId = :uid GROUP BY s.hasSucceeded")
    List<Object[]> countUserAttemptsGroupBySuccess(@Param("uid") Integer userId);

    @Query("SELECT COUNT(DISTINCT s.challengeId) FROM Submission s JOIN User u ON s.userId = u.id WHERE u.team = :teamName AND s.hasSucceeded = true")
    int countTeamDistinctSolves(@Param("teamName") String teamName);

    @Query("SELECT COUNT(s) FROM Submission s JOIN User u ON s.userId = u.id WHERE u.team = :teamName AND s.hasSucceeded = false")
    int countTeamFails(@Param("teamName") String teamName);
}

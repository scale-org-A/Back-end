package com.nsnn.andante.challenge.repository;

import com.nsnn.andante.challenge.dto.ChallengeRecordChartDTO;
import com.nsnn.andante.challenge.dto.ChallengeRecordHistogramDTO;
import com.nsnn.andante.challenge.dto.ChallengeRecordStatCaluateDTO;
import com.nsnn.andante.challenge.dto.MaxSimilarityDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.nsnn.andante.challenge.entity.Record;

import java.util.List;
import java.util.Set;

@Repository
public interface RecordRepository extends JpaRepository<Record, Long> {
    List<Record> findByChallengeIdAndUserId(Integer challengeId, Long userId);

    @Query("SELECT new com.nsnn.andante.challenge.dto.MaxSimilarityDTO(r.challenge.id, MAX(r.similarity)) " +
            "FROM Record r " +
            "WHERE r.user.id = :userId AND r.challenge.id IN :challengeIds " +
            "GROUP BY r.challenge.id")
    Set<MaxSimilarityDTO> findMaxSimilarityByUserId(@Param("userId") Long userId, @Param("challengeIds") List<Integer> challengeIds);

    @Query("SELECT new com.nsnn.andante.challenge.dto.ChallengeRecordChartDTO(r.id, r.similarity, r.createdAt) " +
            "FROM Record r " +
            "WHERE r.user.id = :userId AND r.challenge.id = :challengeId order by r.createdAt")
    List<ChallengeRecordChartDTO> findRecordsByUserAndChallenge(@Param("challengeId") Long challengeId, @Param("userId") Long userId
                                                                );

    @Query("SELECT new com.nsnn.andante.challenge.dto.ChallengeRecordStatCaluateDTO ( " +
            "MIN(r.createdAt), " +
            "CAST(COUNT(DISTINCT SUBSTRING(CAST(r.createdAt AS string), 1, 10)) AS int), " +
            "CAST(COUNT(r) AS int), " +
            "AVG(r.similarity), " +
            "MAX(r.similarity)) " +
            "FROM Record r " +
            "WHERE r.user.id = :userId " +
            "AND r.challenge.id = :challengeId")
    ChallengeRecordStatCaluateDTO calChallengeStats(
            @Param("challengeId") Long challengeId,
            @Param("userId") Long userId

    );

    @Query("SELECT new com.nsnn.andante.challenge.dto.ChallengeRecordHistogramDTO(r.user.id, r.similarity) " +
            "FROM Record r " +
            "WHERE r.challenge.id = :challengeId " +
            "AND r.similarity = (SELECT MAX(r2.similarity) FROM Record r2 WHERE r2.user.id = r.user.id AND r2.challenge.id = :challengeId)" +
            "group by r.user.id, r.similarity")
    List<ChallengeRecordHistogramDTO> findMaxSimilarityByChallengeId(@Param("challengeId") Long challengeId);

    Boolean existsByChallengeIdAndUserId(Integer challengeId, Long userId);

    @Query("SELECT COUNT(DISTINCT r.challengeTitle) FROM Record r WHERE r.user.id = :userId")
    int countDistinctChallengeTitleByUserId(@Param("userId") Long userId);

    List<Record> findByChallengeIdAndUserIdOrderByCreatedAtDesc(Integer challengeId, Long userId, Pageable pageable);
}

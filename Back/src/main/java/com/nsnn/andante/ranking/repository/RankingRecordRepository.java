package com.nsnn.andante.ranking.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.nsnn.andante.ranking.entity.Record;

import java.util.List;
import java.util.Optional;

@Repository
public interface RankingRecordRepository extends JpaRepository<Record, Long> {

    @Query("""
                SELECT r, (SELECT COUNT(r2) + 1 FROM ranking_records r2 WHERE r2.similarity > r.similarity) AS rank
                FROM ranking_records r WHERE r.user.id = :userId
            """)
    Optional<Object[]> findUserRankingBySimilarity(@Param("userId") Long userId);

    @Query("SELECT r FROM ranking_records r LEFT JOIN FETCH r.user ORDER BY r.similarity DESC")
    Page<Record> findAllByOrderBySimilarityDesc(Pageable pageable);

    @Query("""
            SELECT r, 
                        (SELECT COUNT(r2) + 1 FROM ranking_records r2 WHERE r2.similarity > r.similarity 
                        AND r2.challenge.id = r.challenge.id) AS rank
            FROM ranking_records r 
            WHERE r.user.id = :userId 
            AND r.challenge.id = :challengeId
            ORDER BY r.similarity DESC
            """)
    Page<Object[]> findAllByUserAndChallengeOrderBySimilarityDesc(@Param("userId") Long userId, @Param("challengeId") Long challengeId, Pageable pageable);

    @Query("""
                SELECT r, 
                       (SELECT COUNT(r2) + 1 
                        FROM ranking_records r2 
                        WHERE r2.similarity > r.similarity 
                        AND r2.challenge.id = :challengeId) AS rank
                FROM ranking_records r 
                WHERE r.challenge.id = :challengeId
                ORDER BY r.similarity DESC
            """)
    Page<Object[]> findAllByChallengeOrderBySimilarityDesc(@Param("challengeId") Long challengeId, Pageable pageable);


//    @Query("SELECT r FROM Record r ORDER BY r.pitchSimilarity DESC")
//    Page<Record> findAllByOrderByPitchSimilarityDesc(Pageable pageable);
//
//    @Query("SELECT r FROM Record r ORDER BY r.tempoSimilarity DESC")
//    Page<Record> findAllByOrderByTempoSimilarityDesc(Pageable pageable);
}

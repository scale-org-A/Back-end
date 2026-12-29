package com.nsnn.andante.challenge.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nsnn.andante.challenge.entity.Challenge;
import com.nsnn.andante.challenge.entity.ChallengeWithChallengers;

@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, Integer> {

    @Query("SELECT c FROM Challenge c " +
            "LEFT JOIN FETCH c.song s " +
            "LEFT JOIN FETCH s.composer " +
            "LEFT JOIN FETCH s.moods " +
            "WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "AND c.id > :cursor")
    Page<Challenge> findByTitleContainingIgnoreCaseAndIdGreaterThan(@Param("keyword") String keyword,
                                                                    @Param("cursor") Integer cursor,
                                                                    Pageable pageable);

    @Query("SELECT c FROM Challenge c " +
            "LEFT JOIN FETCH c.song s " +
            "LEFT JOIN FETCH s.composer " +
            "LEFT JOIN FETCH s.moods " +
            "WHERE LOWER(s.composer.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "AND c.id > :cursor")
    Page<Challenge> findBySong_Composer_NameContainingIgnoreCaseAndIdGreaterThan(@Param("keyword") String keyword,
                                                                                  @Param("cursor") Integer cursor,
                                                                                  Pageable pageable);

    Optional<Challenge> findFirstBySongId(Integer songId);

    @Query("SELECT c FROM Challenge c " +
            "LEFT JOIN FETCH c.song s " +
            "LEFT JOIN FETCH s.composer " +
            "LEFT JOIN FETCH s.moods " +
            "WHERE c.id IN " +
            "(SELECT r.challenge.id FROM Record r where r.user.id = :userId) " +
            "AND c.id > :cursor " +
            "ORDER BY c.id " +
            "ASC")
    Slice<Challenge> findsMyChallenges(Long userId, Integer cursor, Pageable pageable);

    @Query("SELECT c FROM Challenge c " +
            "JOIN FETCH c.song s " +
            "JOIN FETCH s.composer " +
            "JOIN FETCH s.instrument " +
            "JOIN FETCH s.sheet " +
            "JOIN FETCH s.moods " +
            "ORDER BY FUNCTION('RAND')")
    List<Challenge> findRandomChallenges(Pageable pageable);

    @Query("""
       SELECT c as challenge, COUNT(DISTINCT r.user.id) as challengers
       FROM Challenge c
            JOIN FETCH c.song s
            JOIN FETCH s.composer
            JOIN FETCH s.instrument
            JOIN FETCH s.sheet
            JOIN FETCH s.moods
            JOIN c.records r
       WHERE r.createdAt BETWEEN :startTime AND :endTime
       GROUP BY c
       ORDER BY challengers DESC
       """)
    List<ChallengeWithChallengers> findPopularChallengesBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT c
    FROM Challenge c
      JOIN FETCH c.song s
      JOIN FETCH s.composer com
      JOIN FETCH s.instrument ins
      LEFT JOIN FETCH s.moods m
    WHERE
      NOT EXISTS (
          SELECT 1
          FROM Record r
          WHERE r.challenge = c
            AND r.user.id = :userId
            AND r.similarity >= 70
      )
    ORDER BY
      (
          COALESCE((
              SELECT SUM(pref.score)
              FROM Preference pref
              WHERE pref.userId = :userId
                AND pref.typeId = 2
                AND pref.itemId = ins.id
          ), 0)
          +
          COALESCE((
              SELECT SUM(pref2.score)
              FROM Preference pref2
              WHERE pref2.userId = :userId
                AND pref2.typeId = 3
                AND pref2.itemId = com.id
          ), 0)
          +
          COALESCE((
            SELECT AVG(pref3.score)
            FROM Preference pref3
            WHERE pref3.userId = :userId
              AND pref3.typeId = 1
              AND pref3.itemId IN (
                  SELECT m2.id
                  FROM Song so
                    JOIN so.moods m2
                  WHERE so.id = s.id
              )
          ), 0)
      ) DESC
    """)
    List<Challenge> findRecommendChallenge(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT "+
            "c.title " +
            "FROM Challenge c  " +
            "where c.id = :challengeId ")
    String findChallengeTitle(
            @Param("challengeId") Long challengeId
    );

    @Query("SELECT "+
            "u.nickname " +
            "FROM User u  " +
            "where u.id = :userId ")
    String findUserNickName(
            @Param("userId") Long userId
    );

    @Query("SELECT c.id, c.likes FROM Challenge c")
    List<Object[]> selectIdAndLikes();

    @Query("SELECT c FROM Challenge c " +
            "JOIN FETCH c.song s " +
            "JOIN FETCH s.composer " +
            "JOIN FETCH s.instrument " +
            "JOIN FETCH s.sheet " +
            "JOIN FETCH s.moods " +
            "WHERE c.id IN :challengeIds " +
            "AND c.id > :cursor " +
            "ORDER BY c.id ASC")
    Slice<Challenge> findByIdIn(List<Integer> challengeIds, Integer cursor, Pageable pageable);

    @Query("""
                SELECT DISTINCT c
                FROM Challenge c
                JOIN FETCH c.song s
                JOIN FETCH s.composer com
                JOIN FETCH s.instrument ins
                LEFT JOIN FETCH s.moods m
                WHERE LOWER(com.name) LIKE LOWER(CONCAT('%', :composerName, '%'))
                AND s.id != :songId
                ORDER BY RAND()
            """)
    List<Challenge> findRandomChallengesByComposerName(
        @Param("songId") Integer songId,
        @Param("composerName") String composerName,
        Pageable pageable
    );

    Optional<Challenge> findFirstByTitleIgnoreCase(String title);
}

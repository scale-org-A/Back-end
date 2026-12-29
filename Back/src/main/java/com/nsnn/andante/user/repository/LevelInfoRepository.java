package com.nsnn.andante.user.repository;

import com.nsnn.andante.user.entity.LevelInfo;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LevelInfoRepository extends JpaRepository<LevelInfo, Integer> {
    @Query("SELECT l FROM LevelInfo l WHERE l.accumulatedExp <= :exp ORDER BY l.level desc LIMIT 1")
    Optional<LevelInfo> findCurrentLevelByExp(@Param("exp") int exp);

    @Query("SELECT l FROM LevelInfo l WHERE l.level = :currentLevel + 1")
    Optional<LevelInfo> findNextLevel(@Param("currentLevel") int currentLevel);

    @Query("SELECT l FROM LevelInfo l WHERE l.accumulatedExp <= :exp ORDER BY l.level DESC LIMIT 1")
    Optional<LevelInfo> findNowLevel(@Param("exp") int exp);
}
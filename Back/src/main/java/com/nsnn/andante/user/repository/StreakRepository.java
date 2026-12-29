package com.nsnn.andante.user.repository;

import com.nsnn.andante.post.entity.Streak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

@Repository("UserStreak")
public interface StreakRepository extends JpaRepository<Streak, Long> {

    // ✅ 특정 사용자의 이번 달 streak 데이터 가져오기
    @Query("SELECT s FROM Streak s " +
            "WHERE s.user.id = :userId " +
            "AND FUNCTION('MONTH', s.createdAt) = FUNCTION('MONTH', CURRENT_DATE) " +
            "AND FUNCTION('YEAR', s.createdAt) = FUNCTION('YEAR', CURRENT_DATE)")
    List<Streak> findThisMonthStreaksByUserId(Long userId);

    // ✅ 특정 사용자의 최근 N일 Streak 데이터 가져오기
    @Query("SELECT s FROM Streak s " +
            "WHERE s.user.id = :userId " +
            "AND s.createdAt BETWEEN :startDate AND :endDate")
    List<Streak> findRecentStreaksByUserId(@Param("userId") Long userId,
                                           @Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate
    );
}

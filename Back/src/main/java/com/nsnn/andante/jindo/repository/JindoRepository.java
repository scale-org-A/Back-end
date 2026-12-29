package com.nsnn.andante.jindo.repository;

import com.nsnn.andante.jindo.dto.JindoResponse;
import com.nsnn.andante.jindo.entity.Jindo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JindoRepository extends JpaRepository<Jindo, Long> {

    @Query("SELECT new com.nsnn.andante.jindo.dto.JindoResponse(s.id, s.createdAt) " +
            "FROM jindo_streak s " +
            "WHERE s.userId = :userId " +
            "AND s.createdAt BETWEEN :startDate AND :endDate ")
    List<JindoResponse> getStreaksByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate); // LocalDate로 변경

}


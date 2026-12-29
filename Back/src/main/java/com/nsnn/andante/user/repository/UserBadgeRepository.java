package com.nsnn.andante.user.repository;

import com.nsnn.andante.badge.type.BadgeType;
import com.nsnn.andante.user.entity.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {

    List<UserBadge> findByUser_Id(Long id);

    boolean existsByUserIdAndBadgeType(Long userId, BadgeType type);

    List<UserBadge> findByUserId(Long userId);

    Optional<UserBadge> findByUserIdAndBadgeType(Long userId, BadgeType type);

    // ✅ 특정 사용자의 보유 뱃지 조회
    @Query("SELECT ub.badgeType FROM UserBadge ub WHERE ub.user.id = :userId")
    List<BadgeType> findBadgeDataByUserId(Long userId);

    @Query("SELECT ub.badgeType FROM UserBadge ub WHERE ub.user.id = :userId")
    List<BadgeType> findBadgeTypesByUserId(@Param("userId") Long userId);
}
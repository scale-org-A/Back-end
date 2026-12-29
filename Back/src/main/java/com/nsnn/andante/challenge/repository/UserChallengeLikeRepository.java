package com.nsnn.andante.challenge.repository;

import com.nsnn.andante.challenge.entity.UserChallengeLike;
import com.nsnn.andante.challenge.entity.UserChallengeLikeId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface UserChallengeLikeRepository extends JpaRepository <UserChallengeLike, UserChallengeLikeId> {

    // is_active = true(1)인 행만 존재하는지 체크
    @Query("SELECT COUNT(ucl) > 0 " +
            "FROM UserChallengeLike ucl " +
            "WHERE ucl.id.userId = :userId " +
            "  AND ucl.id.challengeId = :challengeId " +
            "  AND ucl.isActive = true")
    boolean existsByUserIdAndChallengeId(@Param("userId") Long userId, @Param("challengeId") Integer challengeId);

    // is_active = true(1)인 행만 리스트로 조회
    @Query("SELECT ucl FROM UserChallengeLike ucl " +
            "WHERE ucl.id.userId = :userId " +
            "  AND ucl.isActive = true")
    List<UserChallengeLike> findByIdUserId(Long userId);

    @Query("SELECT ucl.id.challengeId " +
            "FROM UserChallengeLike ucl " +
            "WHERE ucl.id.userId = :userId " +
            "AND ucl.isActive = TRUE")
    List<Integer> findChallengeIdByUserId(Long userId);

    @Query("SELECT l.id.challengeId FROM UserChallengeLike l WHERE l.id.userId = :userId AND l.id.challengeId IN :challengeIds AND l.isActive = true")
    List<Integer> findLikedChallengeIdsByUserId(@Param("userId") Long userId, @Param("challengeIds") List<Integer> challengeIds);

    Long countByIdChallengeIdAndIsActive(Integer challengeId, boolean isActive);
}

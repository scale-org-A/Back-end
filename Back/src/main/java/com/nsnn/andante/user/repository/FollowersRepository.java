package com.nsnn.andante.user.repository;

import com.nsnn.andante.user.dto.response.HeaderInfoResponseDTO;
import com.nsnn.andante.user.entity.Followers;
import com.nsnn.andante.user.entity.FollowersId;
import com.nsnn.andante.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FollowersRepository extends JpaRepository<Followers, FollowersId> {

    // ✅ 사용자가 팔로잉하는 사람 수 (follower_id = userId)
    @Query("SELECT COUNT(f) FROM Followers f WHERE f.id.followerId = :userId AND f.isActive = true")
    int countFollowingsByUserId(Long userId);

    // ✅ 사용자를 팔로우하는 사람 수 (followee_id = userId)
    @Query("SELECT COUNT(f) FROM Followers f WHERE f.id.followeeId = :userId AND f.isActive = true")
    int countFollowersByUserId(Long userId);

    @Query("SELECT f.followee.id FROM Followers f WHERE f.follower.id = :userId AND f.isActive = true AND f.followee.isDeleted = false")
    List<Long> findFolloweeIdsByFollowerIdAndIsActiveTrueAndFolloweeIsDeletedFalse(@Param("userId") Long userId);

    boolean existsByFollowerIdAndFolloweeIdAndIsActiveTrue(Long followerId, Long followeeId);

    int countByFollowerIdAndIsActiveTrue(Long followerId);

    int countByFolloweeIdAndIsActiveTrue(Long followeeId);

    @Query("SELECT new com.nsnn.andante.user.dto.response.HeaderInfoResponseDTO(u.id, u.nickname, u.imgUrl) " +
            "FROM Followers f JOIN f.followee u " +
            "WHERE f.id.followerId = :followerId " +
            "AND f.isActive = true " +
            "AND u.id > :cursor " +
            "ORDER BY u.id ASC")
    Page<HeaderInfoResponseDTO> findByFollowerIdAndIsActiveTrue(Long followerId, Long cursor, Pageable pageable);

    @Query("SELECT new com.nsnn.andante.user.dto.response.HeaderInfoResponseDTO(u.id, u.nickname, u.imgUrl) " +
            "FROM Followers f JOIN f.follower u " +
            "WHERE f.id.followeeId = :followeeId " +
            "AND f.isActive = true " +
            "AND u.id > :cursor " +
            "ORDER BY u.id ASC")
    Page<HeaderInfoResponseDTO> findByFolloweeIdAndIsActiveTrue(Long followeeId, Long cursor, Pageable pageable);
}
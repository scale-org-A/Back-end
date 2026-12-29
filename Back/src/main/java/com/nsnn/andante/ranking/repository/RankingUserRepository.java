package com.nsnn.andante.ranking.repository;

import com.nsnn.andante.ranking.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RankingUserRepository extends JpaRepository<User, Long> {

    //TODO: Object[] type -> custom Type으로 변경
    @Query("""
                SELECT u, (SELECT COUNT(u2) + 1 FROM ranking_user u2 WHERE u2.exp > u.exp) AS rank
                FROM ranking_user u WHERE u.id = :userId
            """)
    Optional<Object[]> findUserWithRanking(Long userId);

    Page<User> findAllByOrderByExpDesc(Pageable pageable);
}
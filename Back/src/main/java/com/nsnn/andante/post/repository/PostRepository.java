package com.nsnn.andante.post.repository;

import com.nsnn.andante.post.entity.Post;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
                SELECT DISTINCT p FROM Post p
                JOIN FETCH p.user
                LEFT JOIN FETCH p.song s
                LEFT JOIN FETCH s.composer
                WHERE p.id = :postId
            """)
    Optional<Post> findPostWithDetails(@Param("postId") Long postId);

    boolean existsByUserIdAndCreatedAtAfter(Long userId, LocalDateTime dateTime);

    List<Post> findByIdInAndVisibilityTrue(Collection<Long> ids);

    @Query("""
                SELECT DISTINCT p FROM Post p
                JOIN FETCH p.user
                LEFT JOIN FETCH p.song s
                LEFT JOIN FETCH s.composer
                LEFT JOIN FETCH s.moods
                LEFT JOIN FETCH p.instrument
                WHERE p.user.id IN :followeeIds
                AND p.visibility = true
                ORDER BY p.createdAt DESC
            """)
    List<Post> findPostsByFollowees(
            @Param("followeeIds") List<Long> followeeIds,
            Pageable pageable
    );

    @Query("""
                SELECT p FROM Post p
                JOIN FETCH p.user
                LEFT JOIN FETCH p.song s
                LEFT JOIN FETCH s.composer
                LEFT JOIN FETCH s.moods
                LEFT JOIN FETCH p.instrument
                WHERE p.user.id IN :followeeIds
                  AND p.visibility = true
                  AND p.id < :lastPostId
                  AND p.id NOT IN :viewedPostIds
                ORDER BY p.createdAt DESC
            """)
    List<Post> findNextPosts(
            @Param("followeeIds") List<Long> followeeIds,
            @Param("lastPostId") Long lastPostId,
            @Param("viewedPostIds") Set<Long> viewedPostIds,
            Pageable pageable
    );

    @Query("SELECT p FROM Post p WHERE p.visibility = true ORDER BY function('RAND')")
    List<Post> findRandomPosts(Pageable pageable);

    @Query("SELECT c.id FROM Composer c")
    List<Integer> findAllComposerIds();

    @Query("SELECT m.id FROM Mood m")
    List<Integer> findAllMoodIds();

    @Query("SELECT i.id FROM Instrument i")
    List<Integer> findAllInstrumentIds();

    @Query("SELECT p FROM Post p " +
            "JOIN p.song s " +
            "JOIN s.moods m " +
            "WHERE m.id = :moodId AND p.createdAt > :startDate " +
            "ORDER BY p.likes DESC")
    List<Post> findTopPostsByMood(@Param("moodId") Integer moodId,
                                  @Param("startDate") LocalDateTime startDate,
                                  Pageable pageable);

    @Query("SELECT p FROM Post p " +
            "JOIN p.song s " +
            "JOIN s.composer c " +
            "WHERE c.id = :composerId AND p.createdAt > :startDate " +
            "ORDER BY p.likes DESC")
    List<Post> findTopPostsByComposer(@Param("composerId") Integer composerId,
                                      @Param("startDate") LocalDateTime startDate,
                                      Pageable pageable);

    @Query("SELECT p FROM Post p " +
            "JOIN p.instrument i " +
            "WHERE i.id = :instrumentId AND p.createdAt > :startDate " +
            "ORDER BY p.likes DESC")
    List<Post> findTopPostsByInstrument(@Param("instrumentId") Integer instrumentId,
                                        @Param("startDate") LocalDateTime startDate,
                                        Pageable pageable);

    @Query("SELECT p FROM Post p " +
            "WHERE p.createdAt > :startDate " +
            "ORDER BY p.likes DESC")
    List<Post> findTopPosts(@Param("startDate") LocalDateTime startDate,
                            Pageable pageable);

    @Query("SELECT SUM(p.likes) FROM Post p WHERE p.user.id = :userId")
    int countTotalLikesByUserId(@Param("userId") Long userId);

    List<Post> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Post> findByUserIdAndCreatedAtBeforeOrderByCreatedAtDesc(Long userId, LocalDateTime createdAt, Pageable pageable);

    List<Post> findByUserIdAndVisibilityTrueOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Post> findByUserIdAndVisibilityTrueAndCreatedAtBeforeOrderByCreatedAtDesc(Long userId, LocalDateTime createdAt, Pageable pageable);

}

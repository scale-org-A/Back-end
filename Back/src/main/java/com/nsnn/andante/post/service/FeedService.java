package com.nsnn.andante.post.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nsnn.andante.post.dto.FeedResponseDTO;
import com.nsnn.andante.post.dto.PostDTO;
import com.nsnn.andante.post.dto.PreferenceDTO;
import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.repository.PostRepository;
import com.nsnn.andante.post.repository.PreferenceRepository;
import com.nsnn.andante.post.repository.UserPostLikeRepository;
import com.nsnn.andante.post.util.PostMapper;
import com.nsnn.andante.user.entity.Preference;
import com.nsnn.andante.user.repository.FollowersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedService {

    private final PostRepository postRepository;
    private final FollowersRepository followersRepository;
    private final PreferenceRepository preferenceRepository;
    private final UserPostLikeRepository userPostLikeRepository;
    private final RedisTemplate<String, Object> redisObjectTemplate;
    private final RedisTemplate<String, String> redisStringTemplate;
    private final PostMapper postMapper;
    private final ObjectMapper objectMapper;

    private static final String VIEWED_POSTS_SUFFIX = ":viewed_following";
    private static final String LAST_VIEWED_POSTS_SUFFIX = ":last_viewed_following";
    private static final String VIEWED_RECOMMENDED_SUFFIX = ":viewed_recommended";
    private static final String USER_PREFERENCES_SUFFIX = ":userPreferences";

    @Transactional
    public FeedResponseDTO getMainFeed(Long userId, Long lastFollowPostId) {
        System.out.println(userId);

        // 0. 비로그인 시 인기 게시글 Top 4 반환
        if (userId == null) {
            List<PostDTO> popularPosts = getPopularPosts(null, 4);
            return new FeedResponseDTO(null, Collections.emptyList(), popularPosts);
        }

        // 1. 팔로우 게시글 조회
        List<PostDTO> followPosts = getFollowPosts(userId, lastFollowPostId);
        boolean followPostsEmpty = followPosts.isEmpty();
        int followPostCount = followPosts.size();

        // 2. 추천 게시글 조회
        int neededRecommended = 4 - followPostCount;
        List<PostDTO> recommendedPosts = getRecommendedPosts(userId, neededRecommended, followPostsEmpty);

        // 2-1. 추천 게시글 부족 시 랜덤 게시글 추가
        int shortage = neededRecommended - recommendedPosts.size();
        if (shortage > 0) {
            recommendedPosts.addAll(getRandomPosts(userId, shortage));
        }
        int totalSize = followPosts.size() + recommendedPosts.size();
        if (totalSize < 4) {
            recommendedPosts.addAll(getRandomPosts(userId, 4 - totalSize));
        }

        // 3. 마지막 조회 커서 업데이트
        // 팔로우 게시글이 있으면 새로 조회한 마지막 postId, 없으면 Redis에 저장된 값을 사용
        Long followCursor = 1L;
        String lastViewedPostsKey = userId + LAST_VIEWED_POSTS_SUFFIX;
        if (!followPosts.isEmpty()) {
            followCursor = followPosts.get(followPosts.size() - 1).getPostId();
            redisObjectTemplate.opsForValue().set(lastViewedPostsKey, followCursor);
        } else {
            Long tempCursor = getLongFromRedis(lastViewedPostsKey);
            if (tempCursor != null) {
                followCursor = tempCursor;
            }
        }

        return new FeedResponseDTO(followCursor, followPosts, recommendedPosts);
    }

    private List<PostDTO> getFollowPosts(Long userId, Long lastFollowPostId) {
        String viewedPostsKey = userId + VIEWED_POSTS_SUFFIX;
        String lastViewedPostsKey = userId + LAST_VIEWED_POSTS_SUFFIX;

        // 1. 팔로잉 목록 조회
        List<Long> followeeIds = followersRepository.findFolloweeIdsByFollowerIdAndIsActiveTrueAndFolloweeIsDeletedFalse(userId);

        // 2. 이미 본 게시글 조회
        Set<Object> rawSet = redisObjectTemplate.opsForSet().members(viewedPostsKey);
        Set<Long> viewedPostIds = rawSet.stream().map(obj -> Long.valueOf(obj.toString())).collect(Collectors.toSet());

        // 3. lastFollowPostId가 null이면 마지막으로 본 기록 조회
        if (lastFollowPostId == null) {
            lastFollowPostId = getLongFromRedis(lastViewedPostsKey);
        }

        List<Post> newPosts;
        // 4. 조회 이력이 없거나 커서가 없으면 초기 게시글 조회
        if (lastFollowPostId == null || viewedPostIds.isEmpty()) {
            newPosts = postRepository.findPostsByFollowees(followeeIds, PageRequest.of(0, 2));
        } else {
            newPosts = postRepository.findNextPosts(followeeIds, lastFollowPostId, viewedPostIds, PageRequest.of(0, 2));
        }

        // 5. 조회된 게시글 DTO 변환, 조회 이력 추가
        List<PostDTO> postDTOs = new ArrayList<>();
        for (Post post : newPosts) {
            boolean isFollowing = followersRepository.existsByFollowerIdAndFolloweeIdAndIsActiveTrue(userId, post.getUser().getId());
            boolean isLiked = userPostLikeRepository.existsByUserIdAndPostIdAndIsLikedTrue(userId, post.getId());
            PostDTO dto = postMapper.toPostDTO(post, isFollowing, isLiked);
            postDTOs.add(dto);
            redisObjectTemplate.opsForSet().add(viewedPostsKey, post.getId());
        }

        return postDTOs;
    }

    private List<PostDTO> getRecommendedPosts(Long userId, int neededCount, boolean followPostsEmpty) {
        String viewedPostsKey = userId + VIEWED_POSTS_SUFFIX;
        String viewedRecommendedKey = userId + VIEWED_RECOMMENDED_SUFFIX;

        // 1. 유저 선호도 목록 조회
        List<PreferenceDTO> preferences = getUserPreferences(userId);
        // 상위 6개 선호도만 사용
        if (preferences.size() > 6) {
            preferences = preferences.subList(0, 6);
        }

        // 2. 추천 게시글의 조회 이력 조회
        Set<Object> viewedPostIds = redisObjectTemplate.opsForSet().members(viewedRecommendedKey);
        if (viewedPostIds == null) {
            viewedPostIds = new HashSet<>();
        }

        // 3. 선호도에 따라 추천 게시글 ID 수집
        List<Long> recommendedIds = new ArrayList<>();
        outer:
        for (PreferenceDTO pref : preferences) {
            String redisKey = makePopularPostsKey(pref.getPreferenceTypeId(), pref.getItemId());
            if (redisKey == null) continue;
            String json = redisStringTemplate.opsForValue().get(redisKey);
            if (json == null) continue;
            try {
                List<Long> postIds = objectMapper.readValue(json, new TypeReference<List<Long>>() {});
                for (Long pid : postIds) {
                    if (!viewedPostIds.contains(String.valueOf(pid))) {
                        recommendedIds.add(pid);
                        if (recommendedIds.size() == neededCount) {
                            break outer;
                        }
                    }
                }
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }

        // 4. 보여줄 부족하면 조회 기록 삭제
        if (recommendedIds.size() < neededCount) {
            redisStringTemplate.delete(viewedRecommendedKey);
            if (followPostsEmpty) {
                redisObjectTemplate.delete(viewedPostsKey);
            }
        }

        // 5. 추천 게시글 DTO 변환, 조회 이력 추가
        if (!recommendedIds.isEmpty()) {
            List<Post> posts = postRepository.findByIdInAndVisibilityTrue(recommendedIds);
            List<PostDTO> dtos = new ArrayList<>();
            for (Post post : posts) {
                boolean isFollowing = followersRepository.existsByFollowerIdAndFolloweeIdAndIsActiveTrue(userId, post.getUser().getId());
                boolean isLiked = userPostLikeRepository.existsByUserIdAndPostIdAndIsLikedTrue(userId, post.getId());
                PostDTO dto = postMapper.toPostDTO(post, isFollowing, isLiked);
                dtos.add(dto);
                redisObjectTemplate.opsForSet().add(viewedRecommendedKey, String.valueOf(post.getId()));
            }
            return dtos;
        }

        return new ArrayList<>();
    }

    private List<PreferenceDTO> getUserPreferences(Long userId) {
        String preferenceKey = userId + USER_PREFERENCES_SUFFIX;
        Object cached = redisObjectTemplate.opsForValue().get(preferenceKey);
        if (cached instanceof String) {
            String json = (String) cached;
            if (!json.isEmpty()) {
                try {
                    return objectMapper.readValue(json, new TypeReference<List<PreferenceDTO>>() {});
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                }
            }
        }
        // DB에서 선호도 조회 후 Redis에 캐싱
        List<Preference> preferencesFromDB = preferenceRepository.findByUserIdOrderByScoreDesc(userId);
        List<PreferenceDTO> preferenceDTOs = preferencesFromDB.stream()
                .map(PostMapper::toPreferenceDTO)
                .collect(Collectors.toList());
        try {
            String jsonToStore = objectMapper.writeValueAsString(preferenceDTOs);
            redisObjectTemplate.opsForValue().set(preferenceKey, jsonToStore);
            redisObjectTemplate.expire(preferenceKey, Duration.ofHours(1));
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return preferenceDTOs;
    }

    private String makePopularPostsKey(int preferenceTypeId, int itemId) {
        switch (preferenceTypeId) {
            case 1: return "popularPosts:mood:" + itemId;
            case 2: return "popularPosts:instrument:" + itemId;
            case 3: return "popularPosts:composer:" + itemId;
            default: return null;
        }
    }

    private List<PostDTO> getRandomPosts(Long userId, int count) {
        List<Post> randomPosts = postRepository.findRandomPosts(PageRequest.of(0, count));
        List<PostDTO> postDTOs = new ArrayList<>();
        for (Post post : randomPosts) {
            boolean isFollowing = false;
            boolean isLiked = false;
            if (userId != null) {
                isFollowing = followersRepository
                        .existsByFollowerIdAndFolloweeIdAndIsActiveTrue(userId, post.getUser().getId());
                isLiked = userPostLikeRepository
                        .existsByUserIdAndPostIdAndIsLikedTrue(userId, post.getId());
            }
            PostDTO dto = postMapper.toPostDTO(post, isFollowing, isLiked);
            postDTOs.add(dto);
        }
        return postDTOs;
    }

    private List<PostDTO> getPopularPosts(Long userId, int count) {
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
        List<Post> popularPosts = postRepository.findTopPosts(oneWeekAgo, PageRequest.of(0, count));
        List<PostDTO> postDTOs = new ArrayList<>();
        for (Post post : popularPosts) {
            boolean isFollowing = userId != null &&
                    followersRepository.existsByFollowerIdAndFolloweeIdAndIsActiveTrue(userId, post.getUser().getId());
            boolean isLiked = userId != null &&
                    userPostLikeRepository.existsByUserIdAndPostIdAndIsLikedTrue(userId, post.getId());
            PostDTO dto = postMapper.toPostDTO(post, isFollowing, isLiked);
            postDTOs.add(dto);
        }
        return postDTOs;
    }

    private Long getLongFromRedis(String key) {
        Object cached = redisObjectTemplate.opsForValue().get(key);
        if (cached != null) {
            try {
                return Long.valueOf(cached.toString());
            } catch (NumberFormatException e) {
                // 변환 실패 시 null 반환
            }
        }
        return null;
    }
}

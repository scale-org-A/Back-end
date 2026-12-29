package com.nsnn.andante.post.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nsnn.andante.challenge.dto.ChallengeResponseDTO;
import com.nsnn.andante.challenge.entity.Instrument;
import com.nsnn.andante.challenge.entity.Record;
import com.nsnn.andante.challenge.entity.Song;
import com.nsnn.andante.challenge.repository.ChallengeRepository;
import com.nsnn.andante.challenge.repository.RecordRepository;
import com.nsnn.andante.challenge.repository.InstrumentRepository;
import com.nsnn.andante.challenge.repository.SongRepository;
import com.nsnn.andante.challenge.util.ChallengeMapper;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.post.dto.*;
import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.exception.PostErrorCode;
import com.nsnn.andante.post.repository.PostRepository;
import com.nsnn.andante.post.repository.PreferenceRepository;
import com.nsnn.andante.post.repository.UserPostLikeRepository;
import com.nsnn.andante.post.service.moduleService.PostBadgeService;
import com.nsnn.andante.post.service.moduleService.StreakService;
import com.nsnn.andante.post.util.PostMapper;
import com.nsnn.andante.post.entity.PostUser;
import com.nsnn.andante.post.repository.PostUserRepository;
import com.nsnn.andante.user.exception.UserErrorCode;
import com.nsnn.andante.upload.service.S3Service;
import com.nsnn.andante.user.service.LevelService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static com.nsnn.andante.challenge.service.ChallengeService.REDIS_RECOMMENDED_CHALLENGE_KEY;

@Service
@RequiredArgsConstructor
public class PostService {

    private final S3Service s3Service;
    private final ChallengeRepository challengeRepository;
    private final PostRepository postRepository;
    private final PostUserRepository postUserRepository;
    private final UserPostLikeRepository userPostLikeRepository;
    private final RecordRepository recordRepository;
    private final SongRepository songRepository;
    private final InstrumentRepository instrumentRepository;
    private final PostMapper postMapper;
    private final LevelService levelService;
    private final PostBadgeService postBadgeService;
    private final StreakService streakService;
    private final ChallengeMapper challengeMapper;
    private final ObjectMapper objectMapper;

    private final RedisTemplate<String, String> redisTemplate;
    private static final int DEFAULT_POST_PAGE_SIZE = 9;
    private static final String REDIS_DAILY_CHALLENGE_POST_EXP_KEY = "daily:challenge:post:exp:";
    private static final String REDIS_DAILY_NORMAL_POST_EXP_KEY = "daily:normal:post:exp:";
    private final PreferenceRepository preferenceRepository;

    @Transactional
    public PostCreateResponseDTO createPost(Long userId, PostCreateRequestDTO requestDTO) {
        if (requestDTO.getVideoUrl() == null
                || requestDTO.getContent() == null) {
            throw new CustomException(PostErrorCode.INVALID_POST_DATA);
        }
        boolean isChallengeUpload = isChallengeUpload(requestDTO);
        boolean isNormalUpload = isNormalUpload(requestDTO);

        if (!isChallengeUpload && !isNormalUpload) {
            throw new CustomException(PostErrorCode.INVALID_POST_COMBINATION);
        }

        PostUser user = postUserRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        Record record;
        Song song;
        Instrument instrument;

        Post post;

        if (isChallengeUpload) {
            record = recordRepository.findById(requestDTO.getRecordId())
                    .orElse(null);
            song = songRepository.findById(requestDTO.getSongId())
                    .orElse(null);
            instrument = instrumentRepository.findById(requestDTO.getInstrumentId())
                    .orElse(null);
            post = postMapper.toChallengePostEntity(requestDTO, user, record, song, instrument);

            song.getMoods().forEach(item -> preferenceRepository.upsertPreference(userId, 1, item.getId()));
            preferenceRepository.upsertPreference(userId, 2, instrument.getId());
            preferenceRepository.upsertPreference(userId, 3, song.getComposer().getId());

            try {
                List<ChallengeResponseDTO> recommendedChallenges = null;
                String recommendedChallengeKey = REDIS_RECOMMENDED_CHALLENGE_KEY + userId;
                Pageable pageable = PageRequest.of(0, 3);
                recommendedChallenges = challengeRepository.findRecommendChallenge(userId, pageable).stream().map(challengeMapper::toDto).toList();

                // List를 JSON 문자열로 직렬화
                String jsonList = objectMapper.writeValueAsString(recommendedChallenges);

                // redis에 저장 및 TTL 설정 (30분)
                redisTemplate.opsForValue().set(recommendedChallengeKey, jsonList, Duration.ofMinutes(30));
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }

        } else {
            post = postMapper.toNormalPostEntity(requestDTO, user);
        }

        String videoUrl = requestDTO.getVideoUrl();

        //videoUrl(s3)에서 동영상을 받아와서 첫 프레임을 s3에 저장 (파일 이름은 videoUrl에서 확장자만 .jpeg로 변경)
        String posterUrl = s3Service.extractAndUploadPoster(videoUrl);
        post.setPosterUrl(posterUrl);

        Post savedPost = postRepository.save(post);
        String activityType = (isNormalUpload) ? "upload" : "challenge";
        streakService.createStreak(userId, activityType);

        // 챌린지 게시글일 경우 하루 최초 업로드 300 경험치 체크
        int exp = 0;
        if (isChallengeUpload) {
            String dailyChallengeExpKey = REDIS_DAILY_CHALLENGE_POST_EXP_KEY + userId;
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime tomorrow = now.plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            Duration untilMidnight = Duration.between(now, tomorrow);
            Boolean isFirstUpload = redisTemplate.opsForValue().setIfAbsent(
                    dailyChallengeExpKey,
                    "uploaded",
                    untilMidnight
            );

            if (Boolean.TRUE.equals(isFirstUpload)) {
                exp = 300; // 하루 최초 챌린지 게시글 업로드 경험치
                levelService.addExperience(userId, exp, "챌린지 게시글 일일 최초 업로드");
            }
        } else {  // 일반 게시글일 경우 하루 최초 업로드 100 경험치 체크
            String dailyNormalExpKey = REDIS_DAILY_NORMAL_POST_EXP_KEY + userId;
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime tomorrow = now.plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            Duration untilMidnight = Duration.between(now, tomorrow);
            Boolean isFirstUpload = redisTemplate.opsForValue().setIfAbsent(
                    dailyNormalExpKey,
                    "uploaded",
                    untilMidnight
            );

            if (Boolean.TRUE.equals(isFirstUpload)) {
                exp = 100; // 하루 최초 챌린지 게시글 업로드 경험치
                levelService.addExperience(userId, exp, "일반 게시글 일일 최초 업로드");
            }
        }

        List<Integer> badges = postBadgeService.calculatePostBadges(savedPost);
        return new PostCreateResponseDTO(savedPost.getId(), exp, badges);
    }

    @Transactional
    public void updatePost(Long postId, Long userId, PostUpdateRequestDTO postUpdateRequestDTO) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(PostErrorCode.POST_NOT_FOUND));

        if (!post.getUser().getId().equals(userId)) {
            throw new CustomException(UserErrorCode.USER_UNAUTHORIZED);
        }

        if (postUpdateRequestDTO.getContent() != null) {
            post.setContent(postUpdateRequestDTO.getContent());
        }

        if (postUpdateRequestDTO.getIsVisible() != null) {
            post.setVisibility(postUpdateRequestDTO.getIsVisible());
        }
    }

    @Transactional
    public void deletePost(Long postId, Long userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(PostErrorCode.POST_NOT_FOUND));

        if (!post.getUser().getId().equals(userId)) {
            throw new CustomException(UserErrorCode.USER_UNAUTHORIZED);
        }

        postRepository.delete(post);
    }

    public boolean isChallengeUpload(PostCreateRequestDTO dto) {
        return dto.getRecordId() != null
                && dto.getSongId() != null
                && dto.getInstrumentId() != null
                && dto.getSimilarity() != null;
    }

    public boolean isNormalUpload(PostCreateRequestDTO dto) {
        return dto.getRecordId() == null
                && dto.getSongId() == null
                && dto.getInstrumentId() == null
                && dto.getSimilarity() == null;
    }

    public PaginatedPostsResponseDTO findMyPosts(Long userId, Long cursor, Integer pageSize) {
        if (userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (cursor == null) {
            cursor = 0L;
        }

        if(pageSize == null) {
            pageSize = DEFAULT_POST_PAGE_SIZE;
        }

        int limit = pageSize + 1;
        Pageable pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());
        List<Post> posts;

        if (cursor == 0) {
            posts = postRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        } else {
            // cursor : 마지막 게시글의 createdAt 값을 밀리초 단위로 나타낸 숫자
            LocalDateTime createdAt = Instant.ofEpochMilli(cursor)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            posts = postRepository.findByUserIdAndCreatedAtBeforeOrderByCreatedAtDesc(userId, createdAt, pageable);
        }

        boolean hasMore = posts.size() > pageSize;
        if (hasMore) posts = posts.subList(0, pageSize);

        Long nextCursor = null;
        if (hasMore && !posts.isEmpty()) {
            nextCursor = Timestamp.valueOf(posts.get(posts.size() - 1).getCreatedAt()).getTime();
        }

        List<PostResponseDTO> postResponseDTOs = posts.stream().map(postMapper::toPostResponseDTO).toList();

        PaginatedPostsResponseDTO response = new PaginatedPostsResponseDTO();
        response.setPosts(postResponseDTOs);
        response.setHasMore(hasMore);
        response.setNextCursor(nextCursor);
        return response;
    }

    public PaginatedPostsResponseDTO findLikedPosts(Long userId, Long cursor, Integer pageSize) {
        if (userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }
        if (pageSize == null) {
            pageSize = DEFAULT_POST_PAGE_SIZE;
        }

        Pageable pageable = PageRequest.of(0, pageSize + 1, Sort.by("id").descending());

        List<PostResponseDTO> likedPosts = userPostLikeRepository.findLikedPostsByUserIdAndCursor(userId, cursor, pageable);

        boolean hasMore = likedPosts.size() > pageSize;
        if (hasMore) {
            likedPosts = likedPosts.subList(0, pageSize);
        }

        Long nextCursor = null;
        if (hasMore && !likedPosts.isEmpty()) {
            nextCursor = likedPosts.get(likedPosts.size() - 1).getPostId();
        }

        PaginatedPostsResponseDTO response = new PaginatedPostsResponseDTO();
        response.setPosts(likedPosts);
        response.setHasMore(hasMore);
        response.setNextCursor(nextCursor);

        return response;
    }

    public PaginatedPostsResponseDTO findUserPosts(Long userId, Long cursor, Integer pageSize) {
        if (userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if(pageSize == null) {
            pageSize = DEFAULT_POST_PAGE_SIZE;
        }

        int limit = pageSize + 1;
        Pageable pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());
        List<Post> posts;

        if (cursor == null || cursor == 0L) {
            posts = postRepository.findByUserIdAndVisibilityTrueOrderByCreatedAtDesc(userId, pageable);
        } else {
            LocalDateTime createdAt = Instant.ofEpochMilli(cursor)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            posts = postRepository.findByUserIdAndVisibilityTrueAndCreatedAtBeforeOrderByCreatedAtDesc(userId, createdAt, pageable);
        }

        boolean hasMore = posts.size() > pageSize;
        if (hasMore) posts = posts.subList(0, pageSize);

        Long nextCursor = null;
        if (hasMore && !posts.isEmpty()) {
            nextCursor = Timestamp.valueOf(posts.get(posts.size() - 1).getCreatedAt()).getTime();
        }

        List<PostResponseDTO> postResponseDTOs = posts.stream().map(postMapper::toPostResponseDTO).toList();

        PaginatedPostsResponseDTO response = new PaginatedPostsResponseDTO();
        response.setPosts(postResponseDTOs);
        response.setHasMore(hasMore);
        response.setNextCursor(nextCursor);

        return response;
    }
}

package com.nsnn.andante.challenge.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nsnn.andante.badge.event.ChallengeUploadEvent;
import com.nsnn.andante.challenge.dto.*;
import com.nsnn.andante.challenge.entity.*;
import com.nsnn.andante.challenge.entity.Record;
import com.nsnn.andante.challenge.exception.ChallengeErrorCode;
import com.nsnn.andante.challenge.repository.ChallengeRepository;
import com.nsnn.andante.challenge.repository.ChallengeRepositoryCustomImpl;
import com.nsnn.andante.challenge.repository.RecordRepository;
import com.nsnn.andante.challenge.repository.UserChallengeLikeRepository;
import com.nsnn.andante.challenge.util.ChallengeMapper;
import com.nsnn.andante.challenge.util.RecordMapper;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.user.entity.User;
import com.nsnn.andante.user.exception.UserErrorCode;
import com.nsnn.andante.user.repository.UserRepository;
import com.nsnn.andante.user.service.LevelService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@AllArgsConstructor
public class ChallengeService {

    private final ApplicationEventPublisher eventPublisher;
    private final ChallengeRepository challengeRepository;
    private final UserChallengeLikeRepository userChallengeLikeRepository;
    private final RecordRepository recordRepository;
    private final UserRepository userRepository;
    private final ChallengeMapper challengeMapper;
    private final RecordMapper recordMapper;
    private final RedisTemplate<String, String> redisTemplate;
    @Qualifier("redisStreamTemplate")
    private final RedisTemplate<String, Object> redisStreamTemplate;
    private final ObjectMapper objectMapper;
    private static final int DEFAULT_PAGE_SIZE = 18;
    private static final int DEFAULT_LIKE_PAGE_SIZE = 9;
    private static final int DEFAULT_SEARCH_PAGE_SIZE = 6;
    public static final String REDIS_RECOMMENDED_CHALLENGE_KEY = "recommendedChallenges:";
    protected static final String REDIS_TODAY_CHALLENGE_KEY = "todayChallenges";
    protected static final String REDIS_YESTERDAY_POPULAR_CHALLENGE_KEY = "yesterdayPopularChallenges";
    protected static final String REDIS_TWO_HOURS_POPULAR_CHALLENGE_KEY = "twoHourPopularChallenges";
    private static final String REDIS_STREAM_NAME = "andante_stream";
    private static final String REDIS_USER_CHALLENGE_LIKE_THRESHOLD_KEY = "like:throttle:user:challenge:";
    protected static final String REDIS_CHALLENGE_LIKES_KEY = "challenge:like:";
    private static final int REDIS_USER_CHALLENGE_LIKE_THRESHOLD_TTL = 2;
    private static final String REDIS_DAILY_CHALLENGE_EXP_KEY = "daily:challenge:exp:";

    // SSE Emitter를 관리할 쓰레드 세이프한 HashMap (spring boot 애플리케이션은 멀티쓰레드 환경이기 때문)
    private final Map<String, SseEmitter> sseEmitters = new ConcurrentHashMap<>();
    private final ChallengeRepositoryCustomImpl challengeRepositoryCustomImpl;
    private final LevelService levelService;

    public PaginatedChallengeResponseDTO findChallengesByFilter(Long userId, FilterDTO filterDTO, Integer cursor, Integer pageSize) {
        if (userId != null && userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (cursor == null) {
            cursor = 0;
        }

        if (pageSize == null) {
            pageSize = DEFAULT_PAGE_SIZE;
        }

        Pageable pageable = PageRequest.of(0, pageSize);
        Slice<Challenge> challengeList = challengeRepositoryCustomImpl.findByFilter(filterDTO, cursor, pageable);
        // Challenge → ChallengeResponseDTO 변환
        List<ChallengeResponseDTO> challengeResponseDTOList = challengeList.stream()
                .map(challengeMapper::toDto)
                .collect(Collectors.toList());

        if (userId != null) {

            // 검색된 challenge 에 대해서만 좋아요, 유사도 가져와서 setting
            List<Integer> challengeIds = challengeList.stream().map(Challenge::getId).toList();

            // 좋아요 여부 한 번의 쿼리로 조회
            Set<Integer> likedChallengeIds = new HashSet<>(
                    userChallengeLikeRepository.findLikedChallengeIdsByUserId(userId, challengeIds)
            );

            challengeResponseDTOList.forEach(dto -> dto.setIsLiked(likedChallengeIds.contains(dto.getChallengeId())));

            // 유저별 최대 유사도 가져오기
            Map<Integer, Float> maxSimMap = recordRepository.findMaxSimilarityByUserId(userId, challengeIds).stream()
                    .collect(Collectors.toMap(MaxSimilarityDTO::getChallengeId, MaxSimilarityDTO::getMaxSimilarity));

            challengeResponseDTOList.forEach(dto -> dto.setMaxSimilarity(maxSimMap.getOrDefault(dto.getChallengeId(), null)));
        }

        PaginatedChallengeResponseDTO paginatedChallengeResponseDTO = new PaginatedChallengeResponseDTO();
        paginatedChallengeResponseDTO.setChallenges(challengeResponseDTOList);
        paginatedChallengeResponseDTO.setHasMore(challengeList.hasNext());
        if (!challengeResponseDTOList.isEmpty()) {
            paginatedChallengeResponseDTO.setMaxId(challengeResponseDTOList.get(challengeResponseDTOList.size() - 1).getChallengeId());
        } else {
            paginatedChallengeResponseDTO.setMaxId(0);
        }

        return paginatedChallengeResponseDTO;
    }

    public PaginatedChallengeResponseDTO findMyChallenges(Long userId, Integer cursor, Integer pageSize) {
        if (userId != null && userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (cursor == null) {
            cursor = 0;
        }

        if (pageSize == null) {
            pageSize = DEFAULT_SEARCH_PAGE_SIZE;
        }

        Pageable pageable = PageRequest.of(0, pageSize);

        Slice<Challenge> challengeList = challengeRepository.findsMyChallenges(userId, cursor, pageable);
        List<ChallengeResponseDTO> challengeResponseDTOList = challengeList.stream().map(challengeMapper::toDto).toList();

        // 검색된 challenge 에 대해서만 좋아요, 유사도 가져와서 setting
        List<Integer> challengeIds = challengeList.stream().map(Challenge::getId).toList();

        // 좋아요 여부 한 번의 쿼리로 조회
        Set<Integer> likedChallengeIds = new HashSet<>(
                userChallengeLikeRepository.findLikedChallengeIdsByUserId(userId, challengeIds)
        );

        challengeResponseDTOList.forEach(dto -> dto.setIsLiked(likedChallengeIds.contains(dto.getChallengeId())));

        // 유저별 최대 유사도 가져오기
        Map<Integer, Float> maxSimMap = recordRepository.findMaxSimilarityByUserId(userId, challengeIds).stream()
                .collect(Collectors.toMap(MaxSimilarityDTO::getChallengeId, MaxSimilarityDTO::getMaxSimilarity));

        challengeResponseDTOList.forEach(dto -> dto.setMaxSimilarity(maxSimMap.getOrDefault(dto.getChallengeId(), null)));

        PaginatedChallengeResponseDTO paginatedChallengeResponseDTO = new PaginatedChallengeResponseDTO();
        paginatedChallengeResponseDTO.setChallenges(challengeResponseDTOList);
        paginatedChallengeResponseDTO.setHasMore(challengeList.hasNext());
        if (!challengeResponseDTOList.isEmpty()) {
            paginatedChallengeResponseDTO.setMaxId(challengeResponseDTOList.get(challengeResponseDTOList.size() - 1).getChallengeId());
        } else {
            paginatedChallengeResponseDTO.setMaxId(0);
        }

        return paginatedChallengeResponseDTO;
    }

    public RecommendChallengeResponseDTO findRecommendations(Long userId) {
        RecommendChallengeResponseDTO recommendChallengeResponseDTO = new RecommendChallengeResponseDTO();
        List<ChallengeResponseDTO> recommendedChallenges = new ArrayList<>();

        if (userId != null && userId > 0) {
            recommendedChallenges = findByPreference(userId);
        } else {
            recommendChallengeResponseDTO.setRecommendedChallenges(null);
        }

        // 오늘의 챌린지 조회
        List<ChallengeResponseDTO> todayChallenges = new ArrayList<>();
        String savedTodayChallenge = redisTemplate.opsForValue().get(REDIS_TODAY_CHALLENGE_KEY);
        if (savedTodayChallenge != null && !savedTodayChallenge.isEmpty()) {
            try {
                todayChallenges = objectMapper.readValue(savedTodayChallenge, new TypeReference<>() {});
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }

        // 인기 챌린지 조회 (어제 기준)
        PopularChallengeResponseDTO popularChallengeResponses = new PopularChallengeResponseDTO();
        String savedPopularChallenge = redisTemplate.opsForValue().get(REDIS_YESTERDAY_POPULAR_CHALLENGE_KEY);
        if (savedPopularChallenge != null && !savedPopularChallenge.isEmpty()) {
            try {
                popularChallengeResponses = objectMapper.readValue(savedPopularChallenge, new TypeReference<>() {});
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }

        // 중복 없는 challengeIds 리스트 생성
        Set<Integer> challengeIds = new HashSet<>();
        recommendedChallenges.forEach(c -> challengeIds.add(c.getChallengeId()));
        todayChallenges.forEach(c -> challengeIds.add(c.getChallengeId()));

        List<PopularChallengeDTO> popularChallenges = popularChallengeResponses.getChallenges();
        popularChallenges.forEach(c -> challengeIds.add(c.getChallengeId()));

        if (userId != null && userId > 0) {
            // 좋아요 여부 조회
            Set<Integer> likedChallengeIds = new HashSet<>(userChallengeLikeRepository.findLikedChallengeIdsByUserId(userId, new ArrayList<>(challengeIds)));

            // 유저별 최대 유사도 조회
            Map<Integer, Float> maxSimMap = recordRepository.findMaxSimilarityByUserId(userId, new ArrayList<>(challengeIds))
                    .stream().collect(Collectors.toMap(MaxSimilarityDTO::getChallengeId, MaxSimilarityDTO::getMaxSimilarity));

            // 사용자가 좋아요를 눌렀는지 여부 및 유사도 설정
            for (ChallengeResponseDTO challenge : Stream.of(recommendedChallenges, todayChallenges, popularChallenges).flatMap(Collection::stream).toList()) {
                Integer challengeId = challenge.getChallengeId();
                challenge.setIsLiked(likedChallengeIds.contains(challengeId));
                challenge.setMaxSimilarity(maxSimMap.getOrDefault(challengeId, null));
            }
        }

        // 챌린지 좋아요 수 설정
        for (ChallengeResponseDTO challenge : Stream.of( Optional.of(recommendedChallenges).orElse(Collections.emptyList()), todayChallenges, popularChallenges).flatMap(Collection::stream).toList()) {
            Integer challengeId = challenge.getChallengeId();
            challenge.setLikes(Integer.parseInt(Objects.requireNonNull(redisTemplate.opsForValue().get(REDIS_CHALLENGE_LIKES_KEY + challengeId.toString()))));
        }

        if (userId != null && userId > 0) {
            recommendChallengeResponseDTO.setRecommendedChallenges(recommendedChallenges);
        }
        recommendChallengeResponseDTO.setTodayChallenges(todayChallenges);
        recommendChallengeResponseDTO.setPopularChallenges(popularChallengeResponses);

        return recommendChallengeResponseDTO;
    }

    public PopularChallengeResponseDTO findTwoHoursPopularChallenges(Long userId) {

        // 인기 챌린지 조회 (두 시간 기준)
        PopularChallengeResponseDTO popularChallengeResponses = new PopularChallengeResponseDTO();
        String savedPopularChallenge = redisTemplate.opsForValue().get(REDIS_TWO_HOURS_POPULAR_CHALLENGE_KEY);
        if (savedPopularChallenge != null && !savedPopularChallenge.isEmpty()) {
            try {
                popularChallengeResponses = objectMapper.readValue(savedPopularChallenge, new TypeReference<>() {});
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }

            if (userId != null) {

                List<PopularChallengeDTO> challengeList = popularChallengeResponses.getChallenges();

                // 좋아요 눌렀는지 여부, 유사도 가져와서 setting
                List<Integer> challengeIds = challengeList.stream().map(PopularChallengeDTO::getChallengeId).toList();

                // 좋아요 여부 한 번의 쿼리로 조회
                Set<Integer> likedChallengeIds = new HashSet<>(
                        userChallengeLikeRepository.findLikedChallengeIdsByUserId(userId, challengeIds)
                );

                challengeList.forEach(dto -> dto.setIsLiked(likedChallengeIds.contains(dto.getChallengeId())));

                // 유저별 최대 유사도 가져오기
                Map<Integer, Float> maxSimMap = recordRepository.findMaxSimilarityByUserId(userId, challengeIds).stream()
                        .collect(Collectors.toMap(MaxSimilarityDTO::getChallengeId, MaxSimilarityDTO::getMaxSimilarity));

                challengeList.forEach(dto -> dto.setMaxSimilarity(maxSimMap.getOrDefault(dto.getChallengeId(), null)));
            }

            List<PopularChallengeDTO> challengeList = popularChallengeResponses.getChallenges();
            for(PopularChallengeDTO dto : challengeList) {
                dto.setLikes(Integer.parseInt(Objects.requireNonNull(redisTemplate.opsForValue().get(REDIS_CHALLENGE_LIKES_KEY + dto.getChallengeId().toString()))));
            }
        }

        return popularChallengeResponses;
    }

    public ChallengeDetailResponseDTO findChallengeById(Integer challengeId, Long userId) {

        if (userId != null && userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (challengeId <= 0) {
            throw new CustomException(ChallengeErrorCode.CHALLENGE_ID_BAD_REQUEST);
        }

        Optional<Challenge> challengeOptional = challengeRepository.findById(challengeId);

        // challenge id를 갖는 챌린지 없음
        if (challengeOptional.isEmpty()) {
            throw new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND);
        }

        Challenge challenge = challengeOptional.get();
        ChallengeDetailResponseDTO challengeDetailResponseDTO = challengeMapper.toDetailDto(challenge);
        challengeDetailResponseDTO.setIsLiked(false);

        if (userId != null) {

            // 챌린지 도전 이력 확인
            List<Record> myRecords = recordRepository.findByChallengeIdAndUserId(challengeId, userId);
            List<RecordDTO> myRecordDtoList = recordMapper.toDtoList(myRecords);
            challengeDetailResponseDTO.setMyRecords(myRecordDtoList);

            // 좋아요 이력 확인
            if (userChallengeLikeRepository.existsByUserIdAndChallengeId(userId, challengeId)) {
                challengeDetailResponseDTO.setIsLiked(true);
            }
        }

        return challengeDetailResponseDTO;
    }

    @Transactional
    public ChallengeLikeDTO likeChallenge(Integer challengeId, Long userId) {
        if (challengeId <= 0) {
            throw new CustomException(ChallengeErrorCode.CHALLENGE_ID_BAD_REQUEST);
        }
        if (userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND));

        if (!userRepository.existsById(userId)) {
            throw new CustomException(UserErrorCode.USER_NOT_FOUND);
        }

        // like 엔티티의 복합키 생성
        String key = REDIS_USER_CHALLENGE_LIKE_THRESHOLD_KEY + userId + ":" + challengeId;
        Boolean result = redisTemplate.opsForValue()
                .setIfAbsent(
                        key,
                        "",
                        Duration.ofSeconds(REDIS_USER_CHALLENGE_LIKE_THRESHOLD_TTL)
                );

        if (Boolean.FALSE.equals(result)) {
            // 이미 키가 존재하므로 연타로 간주
            throw new CustomException(ChallengeErrorCode.TOO_MANY_LIKE_REQUESTS);
        }

        UserChallengeLikeId likeId = new UserChallengeLikeId();
        likeId.setUserId(userId);
        likeId.setChallengeId(challengeId);

        Optional<UserChallengeLike> optionalLike = userChallengeLikeRepository.findById(likeId);

        if (optionalLike.isPresent()) {
            // 기존 좋아요 기록이 있다면 상태를 토글합니다.
            UserChallengeLike existingLike = optionalLike.get();
            boolean newStatus = !existingLike.getIsActive();
            existingLike.setIsActive(newStatus);
            userChallengeLikeRepository.save(existingLike);

            // 챌린지의 좋아요 카운트 업데이트
            if (newStatus) {
                challenge.setLikes(challenge.getLikes() + 1);
                redisTemplate.opsForValue().increment(REDIS_CHALLENGE_LIKES_KEY + challengeId, 1);
            } else {
                challenge.setLikes(challenge.getLikes() - 1);
                redisTemplate.opsForValue().increment(REDIS_CHALLENGE_LIKES_KEY + challengeId, -1);
            }
        } else {
            // 좋아요 기록이 없다면 신규로 생성하고, 좋아요 카운트를 증가시킵니다.
            UserChallengeLike newLike = new UserChallengeLike();
            newLike.setId(likeId);
            newLike.setIsActive(true);
            userChallengeLikeRepository.save(newLike);

            challenge.setLikes(challenge.getLikes() + 1);
            redisTemplate.opsForValue().increment(REDIS_CHALLENGE_LIKES_KEY + challengeId, 1);
        }

        ChallengeLikeDTO challengeLikeDTO = new ChallengeLikeDTO();
        challengeLikeDTO.setChallengeId(challengeId);
        challengeLikeDTO.setLikes(userChallengeLikeRepository.countByIdChallengeIdAndIsActive(challengeId, true));

        return challengeLikeDTO;
    }

    public PaginatedChallengeResponseDTO findMyLikes(Long userId, Integer cursor, Integer pageSize) {
        if (userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (cursor == null) {
            cursor = 0;
        }

        if (pageSize == null) {
            pageSize = DEFAULT_LIKE_PAGE_SIZE;
        }

        Pageable pageable = PageRequest.of(0, pageSize);
        List<Integer> myLikesChallengeIds = userChallengeLikeRepository.findChallengeIdByUserId(userId);

        Slice<Challenge> myLikesChallenges = challengeRepository.findByIdIn(myLikesChallengeIds, cursor, pageable);
        List<ChallengeResponseDTO> myLikesChallengeDTOs = myLikesChallenges.stream().map(challengeMapper::toDto).toList();
        // 유저별 최대 유사도 가져오기
        Map<Integer, Float> maxSimMap = recordRepository.findMaxSimilarityByUserId(userId, myLikesChallengeIds).stream()
                .collect(Collectors.toMap(MaxSimilarityDTO::getChallengeId, MaxSimilarityDTO::getMaxSimilarity));

        // 좋아요 & 유사도 정보 설정
        myLikesChallengeDTOs.forEach(dto -> {
            dto.setIsLiked(true);
            dto.setMaxSimilarity(maxSimMap.getOrDefault(dto.getChallengeId(), null));
        });

        PaginatedChallengeResponseDTO paginatedChallengeResponseDTO = new PaginatedChallengeResponseDTO();
        paginatedChallengeResponseDTO.setChallenges(myLikesChallengeDTOs);
        paginatedChallengeResponseDTO.setMaxId(myLikesChallengeDTOs.get(myLikesChallengeDTOs.size() - 1).getChallengeId());
        paginatedChallengeResponseDTO.setHasMore(myLikesChallenges.hasNext());

        return paginatedChallengeResponseDTO;
    }

    public PaginatedChallengeResponseDTO searchChallengesByTitle(Long userId, String keyword, Integer cursor, Integer pageSize) {

        if (userId != null && userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (cursor == null) {
            cursor = 0;
        }

        if (pageSize == null) {
            pageSize = DEFAULT_SEARCH_PAGE_SIZE;
        }

        Pageable pageable = PageRequest.of(0, pageSize);

        // 곡 제목
        Page<Challenge> challengesByTitle = challengeRepository.findByTitleContainingIgnoreCaseAndIdGreaterThan(keyword, cursor, pageable);
        List<ChallengeResponseDTO> challengeResponseDTOListByTitle = challengesByTitle.stream().map(challengeMapper::toDto).toList();

        if (userId != null) {

            // 검색된 챌린지에 대해서만 좋아요, 유사도 select
            List<Integer> challengeIds = challengeResponseDTOListByTitle.stream().map(ChallengeResponseDTO::getChallengeId).toList();
            Set<Integer> likedChallengeIds = new HashSet<>(
                    userChallengeLikeRepository.findLikedChallengeIdsByUserId(userId, challengeIds)
            );

            // 유저별 최대 유사도 가져오기
            Map<Integer, Float> maxSimMap = recordRepository.findMaxSimilarityByUserId(userId, challengeIds).stream()
                    .collect(Collectors.toMap(MaxSimilarityDTO::getChallengeId, MaxSimilarityDTO::getMaxSimilarity));

            // 좋아요 & 유사도 정보 설정
            challengeResponseDTOListByTitle.forEach(dto -> {
                dto.setIsLiked(likedChallengeIds.contains(dto.getChallengeId()));
                dto.setMaxSimilarity(maxSimMap.getOrDefault(dto.getChallengeId(), null));
            });
        }

        PaginatedChallengeResponseDTO paginatedChallengeResponseDTOFoundByTitle = new PaginatedChallengeResponseDTO();
        paginatedChallengeResponseDTOFoundByTitle.setChallenges(challengeResponseDTOListByTitle);
        paginatedChallengeResponseDTOFoundByTitle.setTotalCount(challengesByTitle.getTotalElements());

        if (!challengeResponseDTOListByTitle.isEmpty()) {
            paginatedChallengeResponseDTOFoundByTitle.setMaxId(challengeResponseDTOListByTitle.get(challengeResponseDTOListByTitle.size() - 1).getChallengeId());
        } else {
            paginatedChallengeResponseDTOFoundByTitle.setMaxId(0);
        }

        return paginatedChallengeResponseDTOFoundByTitle;
    }

    public PaginatedChallengeResponseDTO searchChallengesByComposer(Long userId, String keyword, Integer cursor, Integer pageSize) {

        if (userId != null && userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (cursor == null) {
            cursor = 0;
        }

        if (pageSize == null) {
            pageSize = DEFAULT_SEARCH_PAGE_SIZE;
        }

        Pageable pageable = PageRequest.of(0, pageSize);

        // 작곡가
        Page<Challenge> challengesByComposer = challengeRepository.findBySong_Composer_NameContainingIgnoreCaseAndIdGreaterThan(keyword, cursor, pageable);
        List<ChallengeResponseDTO> challengeResponseDTOListByComposer = challengesByComposer.stream().map(challengeMapper::toDto).toList();

        if (userId != null) {

            // 검색된 챌린지에 대해서만 좋아요, 유사도 select
            List<Integer> challengeIds = challengeResponseDTOListByComposer.stream().map(ChallengeResponseDTO::getChallengeId).toList();

            Set<Integer> likedChallengeIds = new HashSet<>(
                    userChallengeLikeRepository.findLikedChallengeIdsByUserId(userId, challengeIds)
            );

            // 유저별 최대 유사도 가져오기
            Map<Integer, Float> maxSimMap = recordRepository.findMaxSimilarityByUserId(userId, challengeIds).stream()
                    .collect(Collectors.toMap(MaxSimilarityDTO::getChallengeId, MaxSimilarityDTO::getMaxSimilarity));

            // 좋아요 & 유사도 정보 설정
            challengeResponseDTOListByComposer.forEach(dto -> {
                dto.setIsLiked(likedChallengeIds.contains(dto.getChallengeId()));
                dto.setMaxSimilarity(maxSimMap.getOrDefault(dto.getChallengeId(), null));
            });
        }

        PaginatedChallengeResponseDTO paginatedChallengeResponseDTOFoundByComposer = new PaginatedChallengeResponseDTO();
        paginatedChallengeResponseDTOFoundByComposer.setChallenges(challengeResponseDTOListByComposer);
        paginatedChallengeResponseDTOFoundByComposer.setTotalCount(challengesByComposer.getTotalElements());

        if (!challengeResponseDTOListByComposer.isEmpty()) {
            paginatedChallengeResponseDTOFoundByComposer.setMaxId(challengeResponseDTOListByComposer.get(challengeResponseDTOListByComposer.size() - 1).getChallengeId());
        } else {
            paginatedChallengeResponseDTOFoundByComposer.setMaxId(0);
        }

        return paginatedChallengeResponseDTOFoundByComposer;
    }

    public SseEmitter makeSseConnection(String correlationId) {

        // 타임아웃 (ms) : 필요하면 설정
        // 기본값 0 = 타임아웃 없음 (주의: 브라우저/네트워크 등에서 강제 종료될 수도 있음)
        SseEmitter emitter = getSseEmitter(correlationId);
        emitter.onError((e) -> {
            System.out.println("SSE connection error: " + correlationId + " / " + e.getMessage());
            sseEmitters.remove(correlationId);
        });

        // 맵에 보관
        sseEmitters.put(correlationId, emitter);
        return emitter;
    }

    private SseEmitter getSseEmitter(String correlationId) {
        SseEmitter emitter = new SseEmitter(0L);

        // 연결(구독) 종료시 후속처리
        emitter.onCompletion(() -> {
            System.out.println("SSE connection completed: " + correlationId);
            sseEmitters.remove(correlationId);
        });
        emitter.onTimeout(() -> {
            System.out.println("SSE connection timeout: " + correlationId);
            emitter.complete();
            sseEmitters.remove(correlationId);
        });
        return emitter;
    }

    public void sendCalculateSimilarityRequest(Long userId, Integer challengeId, CalculateSimilarityRequestDTO calculateSimilarityRequestDTO) {

        Optional<Challenge> challenge = challengeRepository.findById(challengeId);
        if (!challenge.isPresent()) {
            throw new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND);
        }

        Song song = challenge.get().getSong();

        //https://andante.s3.ap-southeast-2.amazonaws.com/system/song/1.mp3
        String songUrl = "https://andante.s3.ap-southeast-2.amazonaws.com/system/song/" + song.getId() + ".mp3";

        try {
            Map<String, Object> message = new HashMap<>();
            message.put("correlationId", calculateSimilarityRequestDTO.getCorrelationId());
            message.put("userId", userId);
            message.put("challengeId", challengeId);
            message.put("songUrl", songUrl);
            message.put("videoUrl", calculateSimilarityRequestDTO.getVideoUrl());

            // Redis Stream에 메시지 추가 (XADD 역할)
            RecordId recordId = redisStreamTemplate.opsForStream().add(REDIS_STREAM_NAME, message);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new CustomException(ChallengeErrorCode.SIMILARITY_REQUEST_ERROR);
        }
    }

    public void handleCalculatedSimilarity(CalculateSimilarityResponseDTO calculateSimilarityResponseDTO) {
        String correlationId = calculateSimilarityResponseDTO.getCorrelationId();
        SseEmitter emitter = sseEmitters.get(correlationId);

        if (emitter != null) {
            try {
                // 에러 상태 확인
                if ("error".equals(calculateSimilarityResponseDTO.getStatus())) {
                    emitter.send(SseEmitter.event()
                            .data(calculateSimilarityResponseDTO));  // DTO 전체를 전송
                    emitter.complete();
                    return;
                }

                // 결과 유효성 검사
                if (calculateSimilarityResponseDTO.getResult() < 0 ||
                        calculateSimilarityResponseDTO.getResult() > 1) {
                    throw new CustomException(ChallengeErrorCode.INVALID_SIMILARITY_RESULT);
                }

                // 기록 저장 후 획득 뱃지 가져옴
                calculateSimilarityResponseDTO = uploadChallenge(
                        calculateSimilarityResponseDTO.getUserId(),
                        calculateSimilarityResponseDTO.getChallengeId(),
                        calculateSimilarityResponseDTO
                );

                // 정상 처리
                calculateSimilarityResponseDTO.setStatus("success");  // 성공 상태 설정
                emitter.send(SseEmitter.event().data(calculateSimilarityResponseDTO));
                emitter.complete();

            } catch (CustomException e) {
                try {
                    // CustomException 발생 시 DTO에 에러 정보를 담아 전송
                    calculateSimilarityResponseDTO.setStatus("error");
                    calculateSimilarityResponseDTO.setError(e.getMessage());
                    calculateSimilarityResponseDTO.setErrorCode(e.getErrorCode().toString());

                    emitter.send(SseEmitter.event().data(calculateSimilarityResponseDTO));
                } catch (IOException ex) {
                    emitter.completeWithError(ex);
                }
            } catch (Exception e) {
                try {
                    // 기타 예외 발생 시 DTO에 에러 정보를 담아 전송
                    calculateSimilarityResponseDTO.setStatus("error");
                    calculateSimilarityResponseDTO.setError("내부 서버 오류가 발생했습니다.");
                    calculateSimilarityResponseDTO.setErrorCode("INTERNAL_SERVER_ERROR");

                    emitter.send(SseEmitter.event().data(calculateSimilarityResponseDTO));
                } catch (IOException ex) {
                    emitter.completeWithError(ex);
                }
            } finally {
                sseEmitters.remove(correlationId);
            }
        }
    }

    @Transactional
    public CalculateSimilarityResponseDTO uploadChallenge(Long userId,
                                                          Integer challengeId,
                                                          CalculateSimilarityResponseDTO dto) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        String pitches = toString(dto.getPitchSimilarities());
        String tempos = toString(dto.getTempoSimilarities());
        Float similarity = (float) (Math.round(dto.getResult() * 100 * 100) / 100.0);

        // Record 생성 및 저장
        Record record = Record.builder()
                .user(user)
                .challenge(challenge)
                .challengeTitle(challenge.getTitle())
                .pitchSimilarities(pitches)
                .tempoSimilarities(tempos)
                .similarity(similarity)
                .createdAt(LocalDateTime.now())
                .build();

        record = recordRepository.save(record);
        dto.setRecordId(record.getId());
        dto.setResult(similarity);

        if(!recordRepository.existsByChallengeIdAndUserId(challengeId, userId)) {
            challenge.setChallengers(challenge.getChallengers() + 1);
            challengeRepository.save(challenge);
        }

        // 하루 최초 참여 체크 및 경험치 지급
        String dailyExpKey = REDIS_DAILY_CHALLENGE_EXP_KEY + userId;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        Duration untilMidnight = Duration.between(now, tomorrow);
        Boolean isFirstParticipation = redisTemplate.opsForValue().setIfAbsent(
                dailyExpKey,
                "participated",
                untilMidnight // 24시간 후 자동 삭제
        );

        // 하루 최초 참여시 경험치 500 지급
        if (Boolean.TRUE.equals(isFirstParticipation)) {
            levelService.addExperience(userId, 500, "챌린지 일일 최초 참여");
        }

        // 챌린지 업로드 이벤트 발행
        ChallengeUploadEvent event = new ChallengeUploadEvent(
                userId,
                challengeId,
                challenge.getSong().getComposer().getId(),
                challenge.getSong().getLevel(),
                dto.getResult()
        );
        eventPublisher.publishEvent(event);
        dto.setBadges(event.getAcquiredBadges());
        return dto;
    }

    private List<ChallengeResponseDTO> findByPreference(Long userId) {
        if (userId == null || userId <= 0) {
            throw new CustomException(UserErrorCode.USER_NOT_FOUND);
        }

        List<ChallengeResponseDTO> recommendedChallenges = null;

        // redis에 캐싱된 데이터가 있는지 먼저 탐색
        String recommendedChallengeKey = REDIS_RECOMMENDED_CHALLENGE_KEY + userId;
        String savedRecommendedChallenges = redisTemplate.opsForValue().get(recommendedChallengeKey);

        if (savedRecommendedChallenges != null && !savedRecommendedChallenges.isEmpty()) {
            try {
                // JSON 문자열을 List<ChallengeResponseDTO> 로 역직렬화
                recommendedChallenges = objectMapper.readValue(
                        savedRecommendedChallenges,
                        new TypeReference<List<ChallengeResponseDTO>>() {
                        }
                );
                // redis에 저장된 데이터의 만료시간을 초기화 (30분 연장)
                redisTemplate.expire(recommendedChallengeKey, Duration.ofMinutes(30));
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        } else {
            try {
                // redis에 키가 없다면 DB에서 가져옴
                Pageable pageable = PageRequest.of(0, 3);
                recommendedChallenges = challengeRepository.findRecommendChallenge(userId, pageable).stream().map(challengeMapper::toDto).toList();
                System.out.println(recommendedChallenges.size());

                // List를 JSON 문자열로 직렬화
                String jsonList = objectMapper.writeValueAsString(recommendedChallenges);

                // redis에 저장 및 TTL 설정 (예: 30분)
                redisTemplate.opsForValue().set(recommendedChallengeKey, jsonList, Duration.ofMinutes(30));
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }

        return recommendedChallenges;
    }

    private String toString(Float[] similarities) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < similarities.length; i++) {
            float num = similarities[i] * 100f;
            result.append(String.format("%.2f", num)).append(",");
        }
        return result.toString();
    }

    public List<RecordDTO> findMyRecords(Integer challengeId, Long userId) {
        if(userId == null || userId <= 0) {
            throw new CustomException(UserErrorCode.USER_NOT_FOUND);
        }

        if(challengeId == null || challengeId <= 0) {
            throw new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND);
        }

        List<RecordDTO> recordDTOS = recordRepository.findByChallengeIdAndUserIdOrderByCreatedAtDesc(challengeId, userId, PageRequest.of(0, 5))
                .stream().map(recordMapper::toDto).toList();

        return recordDTOS;
    }

    public List<ChallengeResponseDTO> findByComposerName(Integer songId, String composerName) {
        if (songId == null || songId <= 0) {
            throw new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND);
        }

        if (composerName == null || composerName.trim().isEmpty()) {
            throw new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND);
        }

        Pageable pageable = PageRequest.of(0, 3); // 3개만 가져오기
        List<Challenge> challengeList = challengeRepository.findRandomChallengesByComposerName(songId, composerName, pageable);

        return challengeList.stream()
                .map(challengeMapper::toDto)
                .collect(Collectors.toList());
    }

    public ChallengeResponseDTO findChallengeByExactTitle(Long userId, String title) {
        Challenge challenge = challengeRepository.findFirstByTitleIgnoreCase(title)
                .orElseThrow(() -> new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND));

        ChallengeResponseDTO dto = challengeMapper.toDto(challenge);

        if (userId != null) {
            // 좋아요 여부 확인
            boolean isLiked = userChallengeLikeRepository.existsByUserIdAndChallengeId(userId, challenge.getId());
            dto.setIsLiked(isLiked);

            // 유저의 최대 유사도 가져오기
            List<Integer> challengeId = List.of(challenge.getId());
            Map<Integer, Float> maxSimMap = recordRepository.findMaxSimilarityByUserId(userId, challengeId)
                    .stream()
                    .collect(Collectors.toMap(MaxSimilarityDTO::getChallengeId, MaxSimilarityDTO::getMaxSimilarity));

            dto.setMaxSimilarity(maxSimMap.getOrDefault(challenge.getId(), null));
        }

        return dto;
    }
}

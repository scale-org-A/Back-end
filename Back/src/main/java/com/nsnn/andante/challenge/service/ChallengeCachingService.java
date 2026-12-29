package com.nsnn.andante.challenge.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nsnn.andante.challenge.dto.ChallengeResponseDTO;
import com.nsnn.andante.challenge.dto.PopularChallengeDTO;
import com.nsnn.andante.challenge.dto.PopularChallengeResponseDTO;
import com.nsnn.andante.challenge.entity.ChallengeWithChallengers;
import com.nsnn.andante.challenge.repository.ChallengeRepository;
import com.nsnn.andante.challenge.util.ChallengeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.nsnn.andante.challenge.service.ChallengeService.*;

@Service
@RequiredArgsConstructor
public class ChallengeCachingService {

    private final ChallengeRepository challengeRepository;
    private final ChallengeMapper challengeMapper;
    private final ObjectMapper objectMapper;
    private final RedisTemplate<String, String> redisTemplate;

    private static final int DEFAULT_RECOMMENDATION_PAGE_SIZE = 3;
    private static final String REDIS_USER_CHALLENGING_CHALLENGE_KEY = "challenging:";

    // 매일 자정 실행
    @Scheduled(cron = "0 0 0 * * *")
    public void saveTodayChallengeToRedis() {
        try {
            Pageable pageable = PageRequest.of(0, DEFAULT_RECOMMENDATION_PAGE_SIZE);
            List<ChallengeResponseDTO> todayChallenge = challengeRepository.findRandomChallenges(pageable).stream().map(challengeMapper::toDto).toList();
            String jsonList = objectMapper.writeValueAsString(todayChallenge);
            redisTemplate.opsForValue().set(REDIS_TODAY_CHALLENGE_KEY, jsonList);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

    }

    // 매일 자정에 어제 인기 챌린지 저장
    @Scheduled(cron = "0 0 0 * * *")
    public void saveYesterdayPopularChallengeToRedis() {
        LocalDateTime startTime = LocalDate.now().minusDays(1).atStartOfDay(); // 어제 0시
        LocalDateTime endTime = LocalDate.now().atStartOfDay();               // 오늘 0시

        savePopularChallengesToRedis(startTime, endTime, REDIS_YESTERDAY_POPULAR_CHALLENGE_KEY, DEFAULT_RECOMMENDATION_PAGE_SIZE);
    }

    // 2시간 간격으로 2시간 동안의 인기 챌린지 저장
    @Scheduled(cron = "0 0 */2 * * *")
    public void saveTwoHoursPopularChallengeToRedis() {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusHours(2);

        savePopularChallengesToRedis(startTime, endTime, REDIS_TWO_HOURS_POPULAR_CHALLENGE_KEY, 10);
    }

    public void savePopularChallengesToRedis(LocalDateTime startTime, LocalDateTime endTime, String redisKey, Integer pageSize) {
        try {
            Pageable pageable = PageRequest.of(0, pageSize);
            List<ChallengeWithChallengers> popularChallenges = challengeRepository.findPopularChallengesBetween(startTime, endTime, pageable);

            List<PopularChallengeDTO> popularChallengeDTOS = popularChallenges.stream()
                    .map(challengeMapper::toPopularDto)
                    .filter(Objects::nonNull)
                    .toList();

            System.out.println(popularChallengeDTOS);

            PopularChallengeResponseDTO popularChallengeResponseDTO = new PopularChallengeResponseDTO();
            popularChallengeResponseDTO.setStartTime(startTime);
            popularChallengeResponseDTO.setEndTime(endTime);
            popularChallengeResponseDTO.setChallenges(popularChallengeDTOS);

            String jsonList = objectMapper.writeValueAsString(popularChallengeResponseDTO);
            redisTemplate.opsForValue().set(redisKey, jsonList);
        } catch (JsonProcessingException e) {
            // 로깅 or 예외 처리
            e.printStackTrace();
        }
    }

    @Scheduled(cron = "0 */10 * * * *")
    public void saveChallengeLikesToRedis() {
        List<Object[]> idAndLikes = challengeRepository.selectIdAndLikes();
        for(Object[] idAndLike : idAndLikes) {
            Integer challengeId = (Integer) idAndLike[0];
            Integer likes = (Integer) idAndLike[1];

            redisTemplate.opsForValue().set(REDIS_CHALLENGE_LIKES_KEY+challengeId, likes.toString());
        }
    }
}
